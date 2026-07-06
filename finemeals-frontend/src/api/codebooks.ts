import type { CodebooksDTO } from "../types/dto/codebooks";
import { finemealsApi, handleApiError } from "./api";

export const codebooksApi = async (): Promise<CodebooksDTO> => {
    try {
        const response = await finemealsApi.get('/codebooks');
        return response.data;
    } catch (error: unknown) {
        return handleApiError(error, 'Failed getting codebooks');
    }
}