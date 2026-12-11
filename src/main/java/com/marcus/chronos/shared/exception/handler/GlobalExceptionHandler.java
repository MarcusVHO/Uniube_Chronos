package com.marcus.chronos.shared.exception.handler;

import com.marcus.chronos.shared.exception.response.ErrorResponse;
import com.marcus.chronos.shared.exception.academic.CampusAlreadyRegisteredException;
import com.marcus.chronos.shared.exception.academic.CampusNotFoundException;
import com.marcus.chronos.shared.exception.academic.DisciplineAlreadyRegisteredException;
import com.marcus.chronos.shared.exception.academic.DisciplineNotFoundException;
import com.marcus.chronos.shared.exception.academic.CityAlreadyRegisteredException;
import com.marcus.chronos.shared.exception.academic.CityNotFoundException;
import com.marcus.chronos.shared.exception.academic.ProfessorLinkAlreadyRegisteredException;
import com.marcus.chronos.shared.exception.academic.ProfessorNotLinkedToDisciplineException;
import com.marcus.chronos.shared.exception.academic.SchoolClassAlreadyRegisteredException;
import com.marcus.chronos.shared.exception.academic.SchoolClassNotFoundException;
import com.marcus.chronos.shared.exception.academic.SubjectAlreadyRegisteredException;
import com.marcus.chronos.shared.exception.academic.SubjectNotFoundException;
import com.marcus.chronos.shared.exception.enrollment.EnrollmentAlreadyRequestedException;
import com.marcus.chronos.shared.exception.enrollment.EnrollmentNotFoundException;
import com.marcus.chronos.shared.exception.enrollment.InvalidEnrollmentStatusException;
import com.marcus.chronos.shared.exception.user.EmailAlreadyRegisteredException;
import com.marcus.chronos.shared.exception.user.RaAlreadyRegisteredException;
import com.marcus.chronos.shared.exception.user.UserNotFoundException;
import com.marcus.chronos.shared.exception.user.InvalidUserStatusException;
import com.marcus.chronos.shared.exception.auth.ForbiddenActionException;
import com.marcus.chronos.shared.exception.auth.InvalidCredentialsException;
import com.marcus.chronos.shared.exception.auth.InvalidPasswordResetTokenException;
import com.marcus.chronos.shared.exception.auth.InvalidRefreshTokenException;
import com.marcus.chronos.shared.exception.auth.LoginBlockedException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(EmailAlreadyRegisteredException.class)
    public ResponseEntity<Object> handleEmailAlreadyRegistered(EmailAlreadyRegisteredException ex) {
        return error(HttpStatus.CONFLICT, "EMAIL_JA_CADASTRADO", ex.getMessage());
    }

    @ExceptionHandler(RaAlreadyRegisteredException.class)
    public ResponseEntity<Object> handleRaAlreadyRegistered(RaAlreadyRegisteredException ex) {
        return error(HttpStatus.CONFLICT, "RA_JA_CADASTRADO", ex.getMessage());
    }

    @ExceptionHandler(CityAlreadyRegisteredException.class)
    public ResponseEntity<Object> handleCityAlreadyRegistered(CityAlreadyRegisteredException ex) {
        return error(HttpStatus.CONFLICT, "CIDADE_JA_CADASTRADA", ex.getMessage());
    }

    @ExceptionHandler(CityNotFoundException.class)
    public ResponseEntity<Object> handleCityNotFound(CityNotFoundException ex) {
        return error(HttpStatus.NOT_FOUND, "CIDADE_NAO_ENCONTRADA", ex.getMessage());
    }

    @ExceptionHandler(CampusAlreadyRegisteredException.class)
    public ResponseEntity<Object> handleCampusAlreadyRegistered(CampusAlreadyRegisteredException ex) {
        return error(HttpStatus.CONFLICT, "CAMPUS_JA_CADASTRADO", ex.getMessage());
    }

    @ExceptionHandler(SubjectAlreadyRegisteredException.class)
    public ResponseEntity<Object> handleSubjectAlreadyRegistered(SubjectAlreadyRegisteredException ex) {
        return error(HttpStatus.CONFLICT, "MATERIA_JA_CADASTRADA", ex.getMessage());
    }

    @ExceptionHandler(SubjectNotFoundException.class)
    public ResponseEntity<Object> handleSubjectNotFound(SubjectNotFoundException ex) {
        return error(HttpStatus.NOT_FOUND, "MATERIA_NAO_ENCONTRADA", ex.getMessage());
    }

    @ExceptionHandler(CampusNotFoundException.class)
    public ResponseEntity<Object> handleCampusNotFound(CampusNotFoundException ex) {
        return error(HttpStatus.NOT_FOUND, "CAMPUS_NAO_ENCONTRADO", ex.getMessage());
    }

    @ExceptionHandler(DisciplineAlreadyRegisteredException.class)
    public ResponseEntity<Object> handleDisciplineAlreadyRegistered(DisciplineAlreadyRegisteredException ex) {
        return error(HttpStatus.CONFLICT, "DISCIPLINA_JA_CADASTRADA", ex.getMessage());
    }

    @ExceptionHandler(DisciplineNotFoundException.class)
    public ResponseEntity<Object> handleDisciplineNotFound(DisciplineNotFoundException ex) {
        return error(HttpStatus.NOT_FOUND, "DISCIPLINA_NAO_ENCONTRADA", ex.getMessage());
    }

    @ExceptionHandler(SchoolClassAlreadyRegisteredException.class)
    public ResponseEntity<Object> handleSchoolClassAlreadyRegistered(SchoolClassAlreadyRegisteredException ex) {
        return error(HttpStatus.CONFLICT, "TURMA_JA_CADASTRADA", ex.getMessage());
    }

    @ExceptionHandler(ProfessorLinkAlreadyRegisteredException.class)
    public ResponseEntity<Object> handleProfessorLinkAlreadyRegistered(ProfessorLinkAlreadyRegisteredException ex) {
        return error(HttpStatus.CONFLICT, "VINCULO_JA_CADASTRADO", ex.getMessage());
    }

    @ExceptionHandler(SchoolClassNotFoundException.class)
    public ResponseEntity<Object> handleSchoolClassNotFound(SchoolClassNotFoundException ex) {
        return error(HttpStatus.NOT_FOUND, "TURMA_NAO_ENCONTRADA", ex.getMessage());
    }

    @ExceptionHandler(ProfessorNotLinkedToDisciplineException.class)
    public ResponseEntity<Object> handleProfessorNotLinkedToDiscipline(ProfessorNotLinkedToDisciplineException ex) {
        return error(HttpStatus.CONFLICT, "PROFESSOR_SEM_VINCULO_COM_DISCIPLINA", ex.getMessage());
    }

    @ExceptionHandler(EnrollmentAlreadyRequestedException.class)
    public ResponseEntity<Object> handleEnrollmentAlreadyRequested(EnrollmentAlreadyRequestedException ex) {
        return error(HttpStatus.CONFLICT, "ACOMPANHAMENTO_JA_SOLICITADO", ex.getMessage());
    }

    @ExceptionHandler(EnrollmentNotFoundException.class)
    public ResponseEntity<Object> handleEnrollmentNotFound(EnrollmentNotFoundException ex) {
        return error(HttpStatus.NOT_FOUND, "ACOMPANHAMENTO_NAO_ENCONTRADO", ex.getMessage());
    }

    @ExceptionHandler(InvalidEnrollmentStatusException.class)
    public ResponseEntity<Object> handleInvalidEnrollmentStatus(InvalidEnrollmentStatusException ex) {
        return error(HttpStatus.CONFLICT, "SITUACAO_INVALIDA", ex.getMessage());
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<Object> handleUserNotFound(UserNotFoundException ex) {
        return error(HttpStatus.NOT_FOUND, "USUARIO_NAO_ENCONTRADO", ex.getMessage());
    }

    @ExceptionHandler(InvalidUserStatusException.class)
    public ResponseEntity<Object> handleInvalidUserStatus(InvalidUserStatusException ex) {
        return error(HttpStatus.CONFLICT, "SITUACAO_INVALIDA", ex.getMessage());
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<Object> handleInvalidCredentials(InvalidCredentialsException ex) {
        return error(HttpStatus.UNAUTHORIZED, "CREDENCIAIS_INVALIDAS", ex.getMessage());
    }

    @ExceptionHandler(ForbiddenActionException.class)
    public ResponseEntity<Object> handleForbiddenAction(ForbiddenActionException ex) {
        return error(HttpStatus.FORBIDDEN, "ACESSO_NEGADO", ex.getMessage());
    }

    @ExceptionHandler(InvalidRefreshTokenException.class)
    public ResponseEntity<Object> handleInvalidRefreshToken(InvalidRefreshTokenException ex) {
        return error(HttpStatus.UNAUTHORIZED, "REFRESH_TOKEN_INVALIDO", ex.getMessage());
    }

    @ExceptionHandler(InvalidPasswordResetTokenException.class)
    public ResponseEntity<Object> handleInvalidPasswordResetToken(InvalidPasswordResetTokenException ex) {
        return error(HttpStatus.BAD_REQUEST, "TOKEN_REDEFINICAO_INVALIDO", ex.getMessage());
    }

    @ExceptionHandler(LoginBlockedException.class)
    public ResponseEntity<Object> handleLoginBlocked(LoginBlockedException ex) {
        return error(HttpStatus.TOO_MANY_REQUESTS, "LOGIN_BLOQUEADO", ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnexpected(Exception ex) {
        log.error("Erro inesperado", ex);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "ERRO_INTERNO", "Erro interno no servidor");
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String fields = ex.getBindingResult().getFieldErrors().stream()
                .map(field -> field.getField() + " " + field.getDefaultMessage())
                .sorted()
                .collect(Collectors.joining("; "));
        return error(status, "DADOS_INVALIDOS", "Campos inválidos: " + fields);
    }

    // Demais erros do próprio Spring MVC (JSON mal formado, rota inexistente, método não permitido...)
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ErrorResponse response = switch (status.value()) {
            case 400 -> new ErrorResponse("REQUISICAO_INVALIDA", "Requisição inválida", 400);
            case 404 -> new ErrorResponse("RECURSO_NAO_ENCONTRADO", "Recurso não encontrado", 404);
            case 405 -> new ErrorResponse("METODO_NAO_PERMITIDO", "Método não permitido", 405);
            case 415 -> new ErrorResponse("TIPO_NAO_SUPORTADO", "Tipo de conteúdo não suportado", 415);
            default -> status.is5xxServerError()
                    ? new ErrorResponse("ERRO_INTERNO", "Erro interno no servidor", status.value())
                    : new ErrorResponse("ERRO_NA_REQUISICAO", "Não foi possível processar a requisição", status.value());
        };
        if (status.is5xxServerError()) {
            log.error("Erro ao processar a requisição", ex);
        }
        return new ResponseEntity<>(response, headers, status);
    }

    private ResponseEntity<Object> error(HttpStatusCode status, String mensagem, String descricao) {
        return ResponseEntity.status(status).body(new ErrorResponse(mensagem, descricao, status.value()));
    }
}
