import type { HasUpdatedAfterGenerationResponseDTO } from "../types/dto/MealPlanNewDTO";
import type { UpdateUserDetailsRequestDTO, UpdateUserWeightRequestDTO, UserDTO, UserWeightHistoryDTO } from "../types/dto/user";
import { finemealsApi, handleApiError } from "./api";

const userApiPrefix = '/users';

export const userApi = async (): Promise<UserDTO> => {
    try {
        const response = await finemealsApi.get(userApiPrefix + '/me');
        return response.data;
    } catch (error: unknown) {
        return handleApiError(error, 'Failed getting user');
    }
}

export const updateUserApi = async (data: UpdateUserDetailsRequestDTO): Promise<UserDTO> => {
    try {
        const response = await finemealsApi.patch(userApiPrefix + '/me', data);
        return response.data;
    } catch (error: unknown) {
        return handleApiError(error, 'Failed updating your details');
    }
}

export const updateUserWeightApi = async (data: UpdateUserWeightRequestDTO): Promise<UserDTO> => {
    try {
        const response = await finemealsApi.post(userApiPrefix + '/me/weights', data);
        return response.data;
    } catch (error: unknown) {
        return handleApiError(error, 'Failed updating your weight');
    }
}

export const hasUpdatedAfterGenerationApi = async (): Promise<HasUpdatedAfterGenerationResponseDTO> => {
    try {
        const response = await finemealsApi.get(userApiPrefix + '/me/plan-status');
        return response.data;
    } catch (error: unknown) {
        return handleApiError(error, 'Failed updating your weight');
    }
}

export const deactivateAccountApi = async (): Promise<void> => {
    try {
        await finemealsApi.delete(userApiPrefix + '/me');
    } catch (error: unknown) {
        return handleApiError(error, 'Deactivation failed');
    }
}

export const userWeightHistoryApi = async (): Promise<UserWeightHistoryDTO> => {
    try {
        const response = await finemealsApi.get(userApiPrefix + '/me/weights');
        return response.data;
    } catch (error: unknown) {
        return handleApiError(error, 'Failed fetching weight history');
    }
}