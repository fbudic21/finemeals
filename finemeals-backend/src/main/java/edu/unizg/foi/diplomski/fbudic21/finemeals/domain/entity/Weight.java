package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "user_weight")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Weight {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "weight", nullable = false, updatable = false)
    private Double userWeight;

    @Column(name = "date", nullable = false, updatable = false)
    private LocalDate date;

    @CreationTimestamp
    @Column(name = "tstamp", updatable = false)
    private LocalDateTime tstamp;
}
