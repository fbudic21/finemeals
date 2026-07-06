import type { NutritionDTO } from "./MealPlanNewDTO";

export interface RecipeDTO {
  id: number;
  title: string;
  image: string;
  imageType: string;
  servings: number;
  readyInMinutes: number;
  healthScore: number;
  instructions: string;
  diets: string[];
  extendedIngredients: RecipeIngredientDTO[];
  nutrition: NutritionDTO;
}

export interface RecipeIngredientDTO {
  id: number;
  name: string;
  originalName: string;
  original: string;
  amount: number;
  unit: string;
}