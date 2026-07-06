import type { PreferencesDTO } from "../types/dto/preferences";
import { finemealsApi, handleApiError } from "./api";

const preferencesApiPrefix = '/preferences';

export const preferenceUpdateApi = async (data: PreferencesDTO): Promise<PreferencesDTO> => {
    try {
        const response = await finemealsApi.put(preferencesApiPrefix, data);
        return response.data;
    } catch (error: unknown) {
        return handleApiError(error, 'Failed updating preferences');
    }
}

export const getPreferencesApi = async (): Promise<PreferencesDTO> => {
    try {
        const response = await finemealsApi.get(preferencesApiPrefix);
        return response.data;
    } catch (error: unknown) {
        return handleApiError(error, 'Failed getting preferences');
    }
}