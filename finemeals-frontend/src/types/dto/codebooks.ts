export interface CodebooksDTO {
    diets: CodebookDTO[],
    intolerances: CodebookDTO[],
    goals: CodebookDTO[],
    activityLevels: CodebookDTO[]
}

interface CodebookDTO {
    value: string,
    label: string
}