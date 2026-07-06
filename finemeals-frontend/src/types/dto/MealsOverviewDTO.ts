export interface MealsOverviewDTO {
    results: MealOverviewDTO[],
    number: number,
    offset: number,
    totalResults: number
}

interface MealOverviewDTO {
    id: number,
    image: string,
    title: string
}