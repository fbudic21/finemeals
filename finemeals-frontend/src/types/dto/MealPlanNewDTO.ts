export interface NutrientDTO {
    name: string;
    amount: number;
    unit: string;
}

export interface NutritionDTO {
    nutrients: NutrientDTO[];
}

export interface RecipeOverviewWithCaloriesDTO {
    id: number;
    title: string;
    image: string;
    imageType: string | null;
    nutrition: NutritionDTO | null;
}

export interface FMPlannedMealDTO {
    mealType: string;
    recipe: RecipeOverviewWithCaloriesDTO;
}

export interface FMDayPlanDTO {
    date: string;
    totalCalories: number;
    meals: FMPlannedMealDTO[];
}

export interface FMWeeklyMealPlanDTO {
    days: FMDayPlanDTO[];
}

export interface ReplaceMealRequestDTO {
    mealId: number;
    mealTypeGroup: string,
    date: string
}

export interface HasUpdatedAfterGenerationResponseDTO {
    isLastUpdateAfterGeneratingMealPlan: boolean
}