package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.GoalEnum;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "calories")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Calories {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "rmr")
    private Double rmr;

    @Column(name = "daily_calories")
    private Double dailyCalories;

    @Enumerated(EnumType.STRING)
    @Column(name = "goal")
    private GoalEnum goal;

    @CreationTimestamp
    @Column(name = "tstamp", updatable = false)
    private LocalDateTime tstamp;
}
