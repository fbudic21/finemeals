import { describe, it, expect } from "vitest";
import type { FMPlannedMealDTO, FMWeeklyMealPlanDTO, ReplaceMealRequestDTO } from "../types/dto/MealPlanNewDTO";
import { getMealCalories, replaceMealInPlan } from "./mealPlanHelpers";

const makeMeal = (
    recipeId: number,
    mealType: string,
    calories: number,
    title = `Recipe ${recipeId}`
): FMPlannedMealDTO => ({
    mealType,
    recipe: {
        id: recipeId,
        title,
        image: "",
        imageType: null,
        nutrition: {
            nutrients: [{ name: "Calories", amount: calories, unit: "kcal" }],
        },
    },
});

const makePlan = (): FMWeeklyMealPlanDTO => ({
    days: [
        {
            date: "2026-07-01",
            totalCalories: 800,
            meals: [
                makeMeal(1, "BREAKFAST", 300),
                makeMeal(2, "LUNCH", 500),
            ],
        },
        {
            date: "2026-07-02",
            totalCalories: 400,
            meals: [makeMeal(3, "BREAKFAST", 400)],
        },
    ],
});

describe("getMealCalories", () => {
    it("returns rounded calories from the recipes nutrients", () => {
        const meal = makeMeal(1, "LUNCH", 349.7);
        expect(getMealCalories(meal)).toBe(350);
    });

    it("returns 0 when nutrition is null", () => {
        const meal: FMPlannedMealDTO = {
            mealType: "LUNCH",
            recipe: { id: 9, title: "x", image: "", imageType: null, nutrition: null },
        };
        expect(getMealCalories(meal)).toBe(0);
    });
});

describe("replaceMealInPlan", () => {
    const target: ReplaceMealRequestDTO = {
        mealId: 1,
        mealTypeGroup: "BREAKFAST",
        date: "2026-07-01",
    };

    it("replaces the old meal with the new meal", () => {
        const plan = makePlan();
        const newMeal = makeMeal(99, "BREAKFAST", 250, "New Breakfast");

        const result = replaceMealInPlan(plan, target, newMeal);

        const day1 = result.days[0];
        const breakfast = day1?.meals.find((m) => m.mealType === "BREAKFAST");
        expect(breakfast?.recipe.id).toBe(99);
        expect(breakfast?.recipe.title).toBe("New Breakfast");
    });

    it("does not change other meals or days", () => {
        const plan = makePlan();
        const newMeal = makeMeal(99, "BREAKFAST", 250);

        const result = replaceMealInPlan(plan, target, newMeal);

        const lunch = result.days[0]?.meals.find((m) => m.mealType === "LUNCH");
        expect(lunch?.recipe.id).toBe(2);

        expect(result.days[1]).toEqual(plan.days[1]);
    });

    it("recalculates daily calories", () => {
        const plan = makePlan();
        const newMeal = makeMeal(99, "BREAKFAST", 250);

        const result = replaceMealInPlan(plan, target, newMeal);

        expect(result.days[0]?.totalCalories).toBe(750);
    });

    it("does not change the original plan", () => {
        const plan = makePlan();
        const newMeal = makeMeal(99, "BREAKFAST", 250);

        replaceMealInPlan(plan, target, newMeal);

        const originalBreakfast = plan.days[0]?.meals.find(
            (m) => m.mealType === "BREAKFAST"
        );
        expect(originalBreakfast?.recipe.id).toBe(1);
        expect(plan.days[0]?.totalCalories).toBe(800);
    });

    it("does not change the plan if no meal is found", () => {
        const plan = makePlan();
        const newMeal = makeMeal(99, "DINNER", 250);
        const noMatch: ReplaceMealRequestDTO = {
            mealId: 999,
            mealTypeGroup: "DINNER",
            date: "2026-07-01",
        };

        const result = replaceMealInPlan(plan, noMatch, newMeal);

        expect(result.days[0]?.meals.map((m) => m.recipe.id)).toEqual([1, 2]);
    });
});