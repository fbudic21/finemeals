package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.List;

@Data
@Entity
@Table(name = "recipe")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Recipe {

    @Id
    @EqualsAndHashCode.Include
    private Long id;

    @Column(name = "title")
    private String recipeTitle;

    @Column(name = "is_stub")
    private Boolean isStub;

    @Column(name = "image_url")
    private String recipeImageUrl;

    @Column(name = "serving_number")
    private Integer numberOfServings;

    @Column(name = "minutes_to_ready")
    private Integer minutesToReady;

    @Column(name = "health_score")
    private Double healthScore;

    @ToString.Exclude
    @ElementCollection
    @CollectionTable(name = "recipe_diets", joinColumns = @JoinColumn(name = "recipe_id"))
    @Column(name = "diet")
    private List<String> diets;

    @ToString.Exclude
    @OneToMany(mappedBy = "recipe", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Nutrients> recipeNutrients;

    @ToString.Exclude
    @OneToMany(mappedBy = "recipe", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RecipeIngredient> extendedIngredients;

    @Column(columnDefinition = "TEXT")
    private String instructions;
}
