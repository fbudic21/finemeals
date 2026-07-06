import { useNavigate } from "react-router-dom";
import type { FMDayPlanDTO, RecipeOverviewWithCaloriesDTO } from "../types/dto/MealPlanNewDTO";
import { Button, Card, Statistic, Tag } from "antd";
import dayjs from "dayjs";
import { SwapOutlined } from "@ant-design/icons";
import Text from "antd/es/typography/Text";

const SLOT_LABELS: Record<string, string> = {
  BREAKFAST: 'Breakfast', LUNCH: 'Lunch', DINNER: 'Dinner', SNACK: 'Snack',
};
const SLOT_COLORS: Record<string, string> = {
  BREAKFAST: 'gold', LUNCH: 'green', DINNER: 'geekblue', SNACK: 'magenta',
};

const getCalories = (recipe: RecipeOverviewWithCaloriesDTO): number | null => {
  const cal = recipe.nutrition?.nutrients.find((n) => n.name === 'Calories');
  return cal ? Math.round(cal.amount) : null;
};

interface Props {
  readonly day: FMDayPlanDTO;
  readonly replacingKey: string | null;
  readonly onReplace: (mealId: number, mealType: string, day: string) => void;
}

export default function MealPlanDayCard({ day, replacingKey, onReplace }: Props) {
  const navigate = useNavigate();

  return (
    <Card
      title={dayjs(day.date).format('dddd, DD.MM.')}
      style={{ height: '100%' }}
      extra={<Statistic value={day.totalCalories} suffix="kcal" styles={{ content: { fontSize: 14 } }} />}
    >
      {day.meals.map((meal) => {
        const calories = getCalories(meal.recipe);
        const rowKey = `${meal.mealType}-${meal.recipe.id}-${day.date}`;
        const isReplacing = replacingKey === rowKey;
        return (
          <div
            key={`${meal.mealType}-${meal.recipe.id}`}
            style={{
              display: 'flex',
              gap: 8,
              alignItems: 'center',
              borderBottom: '1px solid rgba(0,0,0,0.06)',
            }}
          >
            <Button
              onClick={() => navigate(`/meals/${meal.recipe.id}`)}
              aria-label={`View details for ${meal.recipe.title}`}
              style={{
                display: 'flex',
                alignItems: 'center',
                gap: 12,
                height: 'auto',
                padding: '8px 0',
                border: 'none',
                background: 'transparent',
                flex: 1,
                minWidth: 0,
                textAlign: 'left',
                boxShadow: 'none',
                whiteSpace: 'normal'
              }}
            >
              <img
                alt={meal.recipe.title}
                src={meal.recipe.image}
                style={{ width: 56, height: 56, borderRadius: 8, objectFit: 'cover', flexShrink: 0 }}
                onError={(e) => { (e.target as HTMLImageElement).style.visibility = 'hidden'; }}
              />
              <div style={{ minWidth: 0, flex: 1 }}>
                <Tag color={SLOT_COLORS[meal.mealType]} style={{ marginBottom: 4 }}>
                  {SLOT_LABELS[meal.mealType] ?? meal.mealType}
                </Tag>
                <div>
                  <Text strong style={{ fontSize: 13, lineHeight: 1.3 }}>{meal.recipe.title}</Text>
                </div>
                {calories != null && (
                  <Text type="secondary" style={{ fontSize: 12 }}>≈ {calories} kcal</Text>
                )}
              </div>
            </Button>

            <Button
              type="text"
              size="small"
              icon={<SwapOutlined />}
              onClick={() => onReplace(meal.recipe.id, meal.mealType, day.date)}
              aria-label={`Replace ${meal.recipe.title}`}
              title="Replace this meal"
              style={{ flexShrink: 0 }}
              loading={isReplacing}
              disabled={isReplacing}
            />
          </div>
        );
      })}
    </Card>
  );
}