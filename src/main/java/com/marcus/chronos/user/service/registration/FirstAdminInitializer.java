package com.marcus.chronos.user.service.registration;

import com.marcus.chronos.user.dto.request.RegisterUserRequest;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.enums.UserStatus;
import com.marcus.chronos.user.repository.UserRepository;
import jakarta.validation.Validator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.stream.Stream;

/** Cria o primeiro administrador a partir das variáveis ADMIN_*, se ainda não existir nenhum. */
@Slf4j
@Component
public class FirstAdminInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final UserRegister userRegister;
    private final Validator validator;
    private final RegisterUserRequest admin;

    public FirstAdminInitializer(UserRepository userRepository, UserRegister userRegister, Validator validator,
                                 @Value("${chronos.admin.ra:}") String ra,
                                 @Value("${chronos.admin.name:}") String name,
                                 @Value("${chronos.admin.email:}") String email,
                                 @Value("${chronos.admin.password:}") String password) {
        this.userRepository = userRepository;
        this.userRegister = userRegister;
        this.validator = validator;
        this.admin = new RegisterUserRequest(ra, name, email, password);
    }

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.existsByRole(UserRole.ADMIN)) {
            return;
        }
        if (Stream.of(admin.ra(), admin.name(), admin.email(), admin.password()).anyMatch(String::isBlank)) {
            log.warn("Nenhum administrador cadastrado. Defina ADMIN_RA, ADMIN_NAME, ADMIN_EMAIL e ADMIN_PASSWORD");
            return;
        }
        if (!validator.validate(admin).isEmpty()) {
            throw new IllegalStateException("Variáveis ADMIN_* inválidas (a senha deve ter de 8 a 72 caracteres)");
        }
        userRegister.register(admin, UserRole.ADMIN, UserStatus.ATIVO);
        log.info("Primeiro administrador criado");
    }
}
