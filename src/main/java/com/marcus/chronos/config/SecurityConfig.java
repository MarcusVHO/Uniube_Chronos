package com.marcus.chronos.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;

import java.io.IOException;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String ADMIN = "ADMIN";
    private static final String MANAGER = "GESTOR";
    private static final String STUDENT = "ESTUDANTE";

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, ActiveUserJwtConverter jwtConverter) throws Exception {
        AuthenticationEntryPoint unauthorized = (request, response, exception) ->
                write(response, 401, "NAO_AUTENTICADO", "Token ausente, inválido ou expirado");
        AccessDeniedHandler forbidden = (request, response, exception) ->
                write(response, 403, "ACESSO_NEGADO", "Seu perfil não pode realizar esta ação");

        return http
                // API sem sessão e sem cookies: o token vai no cabeçalho, então não há risco de CSRF
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers(HttpMethod.POST, "/auth/login", "/auth/refresh",
                                "/auth/senha/solicitar", "/auth/senha/redefinir", "/users/estudantes/solicitacoes").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/logout").authenticated()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html", "/error").permitAll()
                        .requestMatchers(HttpMethod.POST, "/cidades").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.GET, "/cidades", "/campi", "/materias", "/disciplinas", "/turmas").authenticated()
                        .requestMatchers(HttpMethod.POST, "/campi", "/materias", "/disciplinas", "/turmas").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.POST, "/acompanhamentos").hasRole(STUDENT)
                        .requestMatchers(HttpMethod.GET, "/acompanhamentos").hasRole(STUDENT)
                        .requestMatchers(HttpMethod.PATCH, "/acompanhamentos/*/cancelar").hasRole(STUDENT)
                        .requestMatchers(HttpMethod.POST, "/disciplinas/*/professores", "/turmas/*/professores").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.POST, "/users/professores", "/users/gestores",
                                "/users/administradores", "/users/estudantes/aprovacao-em-massa").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.PATCH, "/users/*/aprovar", "/users/*/rejeitar").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.PATCH, "/users/*/inativar", "/users/*/reativar").hasAnyRole(ADMIN, MANAGER)
                        .requestMatchers(HttpMethod.PUT, "/users/*").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.GET, "/users", "/users/*").hasAnyRole(ADMIN, MANAGER)
                        // Rotas novas ficam bloqueadas até ganharem uma regra aqui
                        .anyRequest().denyAll())
                .oauth2ResourceServer(server -> server
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtConverter))
                        .authenticationEntryPoint(unauthorized)
                        .accessDeniedHandler(forbidden))
                .exceptionHandling(handling -> handling
                        .authenticationEntryPoint(unauthorized)
                        .accessDeniedHandler(forbidden))
                .build();
    }

    // Mesmo formato do ErrorResponse (DP-API-003); só recebe textos fixos
    private static void write(HttpServletResponse response, int status, String message, String description) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"mensagem\":\"%s\",\"descricao\":\"%s\",\"status\":%d}"
                .formatted(message, description, status));
    }
}
