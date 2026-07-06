export const createCacheKey = (offset: number, number: number, intolerances: string[], diet: string): string => {
    return JSON.stringify({ offset, number, intolerances: [...intolerances].sort((a, b) => a.localeCompare(b)), diet });
}