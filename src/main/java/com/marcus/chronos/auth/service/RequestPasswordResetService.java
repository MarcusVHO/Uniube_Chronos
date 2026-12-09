package com.marcus.chronos.auth.service;

import com.marcus.chronos.auth.entity.PasswordResetToken;
import com.marcus.chronos.auth.repository.PasswordResetTokenRepository;
import com.marcus.chronos.shared.connector.EmailSender;
import com.marcus.chronos.user.entity.User;
import com.marcus.chronos.user.enums.UserStatus;
import com.marcus.chronos.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

/** O token enviado por e-mail tem o formato "id.segredo"; no banco fica apenas o hash do segredo. */
@Slf4j
@Service
public class RequestPasswordResetService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final EmailSender emailSender;
    private final Duration expiration;
    private final String resetUrl;

    public RequestPasswordResetService(UserRepository userRepository, PasswordResetTokenRepository tokenRepository,
                                       EmailSender emailSender,
                                       @Value("${chronos.security.password-reset-expiration}") Duration expiration,
                                       @Value("${chronos.frontend.reset-url}") String resetUrl) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.emailSender = emailSender;
        this.expiration = expiration;
        this.resetUrl = resetUrl;
    }

    /** Não informa se o RA existe: quem chama responde sempre o mesmo, com ou sem e-mail enviado. */
    @Transactional
    public void request(String ra) {
        User user = userRepository.findByRa(ra.strip())
                .filter(found -> found.getStatus() == UserStatus.ATIVO)
                .orElse(null);
        if (user == null) {
            return;
        }
        tokenRepository.findByUserIdAndUsedAtIsNull(user.getId()).forEach(PasswordResetToken::markUsed);
        String secret = TokenSecrets.generate();
        UUID id = UUID.randomUUID();
        tokenRepository.save(new PasswordResetToken(id, user.getId(), TokenSecrets.hash(secret),
                LocalDateTime.now().plus(expiration)));
        try {
            emailSender.send(user.getEmail(), "Redefinição de senha - Chronos", message(id + "." + secret));
        } catch (RuntimeException ex) {
            // Falha de envio não pode revelar que o RA existe; sem dados pessoais no log (DP-LOG-003)
            log.error("Falha ao enviar e-mail de redefinição de senha (usuário id {})", user.getId(), ex);
        }
    }

    private String message(String token) {
        return "Recebemos um pedido para redefinir a senha do seu acesso ao Chronos.\n\n"
                + "Para escolher uma nova senha, acesse o link abaixo (válido por " + expiration.toMinutes() + " minutos):\n"
                + resetUrl + "?token=" + token + "\n\n"
                + "Se você não fez esse pedido, ignore este e-mail.";
    }
}
