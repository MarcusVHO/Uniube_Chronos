package com.marcus.chronos.enrollment.dto.response;

import com.marcus.chronos.academic.enums.DisciplineType;
import com.marcus.chronos.academic.enums.Shift;
import com.marcus.chronos.enrollment.enums.EnrollmentOrigin;
import com.marcus.chronos.enrollment.enums.EnrollmentStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

public record EnrollmentResponse(
        @Schema(description = "Identificador do acompanhamento")
        Long id,
        @Schema(description = "Situação")
        EnrollmentStatus status,
        @Schema(description = "Como o acompanhamento foi criado")
        EnrollmentOrigin origin,
        @Schema(description = "Justificativa da rejeição, se houver")
        String rejectionReason,
        @Schema(description = "Data da solicitação")
        LocalDateTime requestedAt,
        @Schema(description = "Data da resposta, se houver")
        LocalDateTime respondedAt,
        @Schema(description = "Id da turma")
        Long schoolClassId,
        @Schema(description = "Código da turma")
        String classCode,
        @Schema(description = "Período letivo da turma")
        String period,
        @Schema(description = "Turno da turma")
        Shift shift,
        @Schema(description = "Nome da matéria")
        String subjectName,
        @Schema(description = "Teórica ou prática")
        DisciplineType disciplineType,
        @Schema(description = "Id do campus")
        Long campusId
) {
}
