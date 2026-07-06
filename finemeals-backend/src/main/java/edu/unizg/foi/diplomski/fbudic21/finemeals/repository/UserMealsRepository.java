package edu.unizg.foi.diplomski.fbudic21.finemeals.repository;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.User;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.UserRecipes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface UserMealsRepository extends JpaRepository<UserRecipes, Long> {
    @Modifying
    void deleteByUser(User user);

    @Query(value = """
        SELECT ur.*
        FROM user_recipe ur
        WHERE ur.user_id = :userId
        """, nativeQuery = true)
    List<UserRecipes> getUserRecipesByUserId(@Param("userId") Long userId);

    @Query(value = """
        select ur.*
        from user_recipe ur
        where ur.user_id = :userId
        and ur.recipe_id = :recipeId
        and ur.recipe_type = :mealType
        and ur.recipe_date = :date
        """, nativeQuery = true)
    Optional<UserRecipes> getUserRecipeByUserIdAndRecipeIdAndMealTypeAndDate(@Param("userId") Long userId,
                                                                             @Param("recipeId") Long recipeId,
                                                                             @Param("mealType") String mealType,
                                                                             @Param("date") LocalDate date);
}
