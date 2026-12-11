package com.marcus.chronos.academic.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** Vínculo formal entre um professor e uma disciplina. */
@Entity
@Table(name = "professor_discipline")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProfessorDiscipline {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private Long professorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "discipline_id", nullable = false, updatable = false)
    private Discipline discipline;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public ProfessorDiscipline(Long professorId, Discipline discipline) {
        this.professorId = professorId;
        this.discipline = discipline;
        this.createdAt = LocalDateTime.now();
    }
}
