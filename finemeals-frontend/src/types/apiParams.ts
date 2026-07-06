export interface MealOverviewRequestParams {
    offset: number,
    number: number,
    intolerances: string[] | null,
    diet: string | null,
    cacheKey: string
}