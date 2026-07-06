package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.DietEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.IntoleranceEnum;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "meal_preferences")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class MealPreferences {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @EqualsAndHashCode.Include
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "preferred_diet")
    private DietEnum diet;

    @OneToMany(mappedBy = "mealPreferences", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UserIntolerance> intolerances = new ArrayList<>();

    @Column(name = "number_of_meals")
    private Integer numberOfMeals;

    @CreationTimestamp
    @Column(name = "tstamp", updatable = false)
    private LocalDateTime tstamp;

    @UpdateTimestamp
    @Column(name = "last_update")
    private LocalDateTime lastUpdate;

    public List<IntoleranceEnum> getIntoleranceEnums() {
        return intolerances.stream()
                .map(UserIntolerance::getIntolerance)
                .toList();
    }
}
