import type { FMPlannedMealDTO, FMWeeklyMealPlanDTO, ReplaceMealRequestDTO } from "../types/dto/MealPlanNewDTO";

export const getMealCalories = (meal: FMPlannedMealDTO): number => {
    const cal = meal.recipe.nutrition?.nutrients.find((n) => n.name === 'Calories');
    return cal ? Math.round(cal.amount) : 0;
}

export const replaceMealInPlan = (
    plan: FMWeeklyMealPlanDTO,
    original: ReplaceMealRequestDTO,
    newMeal: FMPlannedMealDTO
): FMWeeklyMealPlanDTO => {
    const days = plan.days.map((day) => {
        if (day.date !== original.date) return day;

        const meals = day.meals.map((m) =>
            m.mealType === original.mealTypeGroup && m.recipe.id === original.mealId
                ? newMeal
                : m
        );

        const totalCalories = meals.reduce((sum, m) => sum + getMealCalories(m), 0);

        return { ...day, meals, totalCalories };
    });

    return { ...plan, days };
}