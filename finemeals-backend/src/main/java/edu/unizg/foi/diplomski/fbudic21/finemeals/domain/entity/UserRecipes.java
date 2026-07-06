package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.MealTypeGroupEnum;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "user_recipe")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class UserRecipes {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipe_id")
    private Recipe recipe;

    @Column(name = "recipe_date")
    private LocalDate recipeDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "recipe_type")
    private MealTypeGroupEnum mealType;

    @Column(name = "target_calories")
    private double targetCalories;

    @CreationTimestamp
    private LocalDateTime tstamp;
}
