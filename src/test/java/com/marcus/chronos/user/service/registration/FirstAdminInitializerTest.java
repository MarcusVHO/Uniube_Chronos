package com.marcus.chronos.user.service.registration;

import com.marcus.chronos.user.dto.request.RegisterUserRequest;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.enums.UserStatus;
import com.marcus.chronos.user.repository.UserRepository;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FirstAdminInitializerTest {

    private final UserRepository repository = mock(UserRepository.class);
    private final UserRegister userRegister = mock(UserRegister.class);
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void createsAdminOnlyWhenThereIsNone() {
        initializer("senha-secreta").run(null);
        verify(userRegister).register(new RegisterUserRequest("1", "Admin", "admin@teste.com", "senha-secreta"),
                UserRole.ADMIN, UserStatus.ATIVO);
    }

    @Test
    void doesNothingWhenAdminExistsOrVariablesAreMissing() {
        initializer("").run(null);
        when(repository.existsByRole(UserRole.ADMIN)).thenReturn(true);
        initializer("senha-secreta").run(null);

        verify(userRegister, never()).register(any(), any(), any());
    }

    @Test
    void refusesWeakPassword() {
        assertThrows(IllegalStateException.class, () -> initializer("123").run(null));
    }

    private FirstAdminInitializer initializer(String password) {
        return new FirstAdminInitializer(repository, userRegister, validator, "1", "Admin", "admin@teste.com", password);
    }
}
