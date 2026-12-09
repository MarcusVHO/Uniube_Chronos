package com.marcus.chronos.academic.entity;

import com.marcus.chronos.academic.enums.DisciplineType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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

/** A parte teórica ou prática de uma matéria, ofertada em um campus. */
@Entity
@Table(name = "discipline")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Discipline {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "campus_id", nullable = false)
    private Campus campus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DisciplineType type;

    @Column(nullable = false, length = 20)
    private String code;

    public Discipline(Subject subject, Campus campus, DisciplineType type, String code) {
        this.subject = subject;
        this.campus = campus;
        this.type = type;
        this.code = code;
    }
}
