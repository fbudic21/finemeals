package edu.unizg.foi.diplomski.fbudic21.finemeals.repository;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {
}
