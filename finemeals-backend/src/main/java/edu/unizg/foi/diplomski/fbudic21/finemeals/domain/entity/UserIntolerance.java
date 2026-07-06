package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.IntoleranceEnum;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "user_intolerance")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class UserIntolerance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "intolerance")
    private IntoleranceEnum intolerance;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "meal_preferences_id", nullable = false)
    private MealPreferences mealPreferences;

    @CreationTimestamp
    @Column(name = "tstamp", updatable = false)
    private LocalDateTime tstamp;
}
