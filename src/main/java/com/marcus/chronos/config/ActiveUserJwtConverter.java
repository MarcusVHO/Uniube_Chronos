package com.marcus.chronos.config;

import com.marcus.chronos.auth.entity.AuthSession;
import com.marcus.chronos.auth.repository.AuthSessionRepository;
import com.marcus.chronos.shared.connector.TokenIssuer;
import com.marcus.chronos.user.entity.User;
import com.marcus.chronos.user.enums.UserStatus;
import com.marcus.chronos.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

/** Consulta o banco a cada requisição, para que a inativação valha mesmo com um token ainda no prazo. */
@Component
@RequiredArgsConstructor
public class ActiveUserJwtConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final UserRepository userRepository;
    private final AuthSessionRepository sessionRepository;

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        String sessionId = jwt.getClaimAsString(TokenIssuer.SESSION_CLAIM);
        if (sessionId == null || sessionRepository.findById(UUID.fromString(sessionId))
                .filter(AuthSession::isActive)
                .isEmpty()) {
            throw new InvalidBearerTokenException("Sessão encerrada");
        }
        User user = userRepository.findById(Long.valueOf(jwt.getSubject()))
                .filter(found -> found.getStatus() == UserStatus.ATIVO)
                .orElseThrow(() -> new InvalidBearerTokenException("Usuário sem acesso"));
        return new JwtAuthenticationToken(jwt, List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())));
    }
}
