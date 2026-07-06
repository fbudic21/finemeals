import type { MealOverviewRequestParams } from "../types/apiParams";
import type { FMPlannedMealDTO, FMWeeklyMealPlanDTO, ReplaceMealRequestDTO } from "../types/dto/MealPlanNewDTO";
import type { MealsOverviewDTO } from "../types/dto/MealsOverviewDTO";
import type { RecipeDTO } from "../types/dto/RecipeDetailsDTO";
import { finemealsApi, handleApiError } from "./api";

export const mealsOverviewApi = async (payload: MealOverviewRequestParams): Promise<MealsOverviewDTO> => {
    try {
        const response = await finemealsApi.get(`/meals?offset=${payload.offset}&number=${payload.number}&diet=${payload.diet}&intolerances=${payload.intolerances}`);
        return response.data;
    } catch (error: unknown) {
        return handleApiError(error, 'Failed fetching meals');
    }
}

export const mealPlanApi = async (): Promise<FMWeeklyMealPlanDTO> => {
    try {
        const response = await finemealsApi.get('/meals/plan');
        return response.data;
    } catch (error: unknown) {
        return handleApiError(error, 'Failed fetching meal plan');
    }
}

export const replaceMealPlanApi = async (payload: ReplaceMealRequestDTO): Promise<FMPlannedMealDTO> => {
    try {
        const response = await finemealsApi.patch('/meals/plan/meal', payload);
        return response.data;
    } catch (error: unknown) {
        return handleApiError(error, 'Failed replacing the meal');
    }
}

export const mealDetailsApi = async (mealId: string): Promise<RecipeDTO> => {
    try {
        const response = await finemealsApi.get(`/meals/${mealId}`);
        return response.data;
    } catch (error: unknown) {
        return handleApiError(error, 'Failed fetching recipe details');
    }
}

export const generateMealPlanApi = async (): Promise<FMWeeklyMealPlanDTO> => {
    try {
        const response = await finemealsApi.post('/meals/plan');
        return response.data;
    } catch (error: unknown) {
        return handleApiError(error, 'Plan generation failed');
    }
}