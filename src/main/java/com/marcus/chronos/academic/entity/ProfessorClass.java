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

/** Delegação de uma turma a um professor; ele passa a ser responsável pelos eventos da turma. */
@Entity
@Table(name = "professor_class")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProfessorClass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private Long professorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "school_class_id", nullable = false, updatable = false)
    private SchoolClass schoolClass;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public ProfessorClass(Long professorId, SchoolClass schoolClass) {
        this.professorId = professorId;
        this.schoolClass = schoolClass;
        this.createdAt = LocalDateTime.now();
    }
}
