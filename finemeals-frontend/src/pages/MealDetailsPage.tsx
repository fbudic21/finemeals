import { useParams } from "react-router-dom";
import type { RecipeDTO } from "../types/dto/RecipeDetailsDTO";
import { useEffect } from "react";
import { Card, Col, Divider, message, Row, Statistic, Tag } from "antd";
import Spinner from "../components/Spinner";
import Title from "antd/es/typography/Title";
import { ClockCircleOutlined, HeartOutlined, TeamOutlined } from "@ant-design/icons";
import Text from "antd/es/typography/Text";
import { useDispatch, useSelector } from "react-redux";
import type { RootState } from "../redux/store";
import { clearMealDetailsError, mealDetailsRequest } from "../redux/mealDetails/action";
import DOMPurify from 'dompurify';

const getNutrient = (recipe: RecipeDTO | null, name: string): number | null => {
  const n = recipe?.nutrition?.nutrients.find((x) => x.name === name);
  return n ? Math.round(n.amount) : null;
};

export default function MealDetailsPage() {
  const dispatch = useDispatch();
  const { id } = useParams<{ id: string }>();
  const { meal, mealDetailsLoading, mealDetailsError } = useSelector((state: RootState) => state.mealDetails);

  useEffect(() => {
    if (!id) return;
    dispatch(mealDetailsRequest(id));
  }, [id, dispatch]);

  useEffect(() => {
    if (mealDetailsError) {
      message.error(mealDetailsError.errorMessage);
      dispatch(clearMealDetailsError());
    }
  }, [mealDetailsError, dispatch]);

  const calories = getNutrient(meal, 'Calories');
  const protein = getNutrient(meal, 'Protein');
  const carbs = getNutrient(meal, 'Carbohydrates');
  const fat = getNutrient(meal, 'Fat');

  if (mealDetailsLoading) {
    return <Spinner />
  }
  if (!meal) {
    return null;
  }
  return (
    <div>
      <Title level={3}>{meal.title}</Title>

      <Row gutter={[16, 16]}>
        <Col xs={24} md={10}>
          <img
            src={meal.image}
            alt={meal.title}
            style={{ width: '100%', borderRadius: 12, objectFit: 'cover' }}
            onError={(e) => { (e.target as HTMLImageElement).style.visibility = 'hidden'; }}
          />
        </Col>

        <Col xs={24} md={14}>
          <Card>
            <Row gutter={16}>
              {meal.readyInMinutes != null && (
                <Col xs={12} sm={8}><Statistic title="Ready in" value={meal.readyInMinutes} suffix="min" prefix={<ClockCircleOutlined />} /></Col>
              )}
              {meal.servings != null && (
                <Col xs={12} sm={8}><Statistic title="Servings" value={meal.servings} prefix={<TeamOutlined />} /></Col>
              )}
              {meal.healthScore != null && (
                <Col xs={12} sm={8}><Statistic title="Health score" value={meal.healthScore} prefix={<HeartOutlined />} /></Col>
              )}
            </Row>
            <Divider />
            {(calories != null || protein != null) && (
              <Row gutter={16} style={{ marginTop: 16 }}>
                {calories != null && <Col xs={12} sm={6}><Statistic title="Calories per Serving" value={calories} suffix="kcal" /></Col>}
                {protein != null && <Col xs={12} sm={6}><Statistic title="Protein" value={protein} suffix="g" /></Col>}
                {carbs != null && <Col xs={12} sm={6}><Statistic title="Carbs" value={carbs} suffix="g" /></Col>}
                {fat != null && <Col xs={12} sm={6}><Statistic title="Fat" value={fat} suffix="g" /></Col>}
              </Row>
            )}
            <Divider />
            {meal.diets?.length > 0 && (
              <div style={{ marginTop: 16 }}>
                {meal.diets.map((d) => <Tag color="green" key={d}>{d}</Tag>)}
              </div>
            )}
          </Card>
        </Col>
      </Row>

      {meal.extendedIngredients?.length > 0 && (
        <Card title="Ingredients" style={{ marginTop: 16 }}>
          <ul style={{ margin: 0, paddingLeft: 20 }}>
            {meal.extendedIngredients.map((ingredient, index) => (
              <li key={`${ingredient.id}-${index}`}><Text>{ingredient.original}</Text></li>
            ))}
          </ul>
        </Card>
      )}

      {meal.instructions && (
        <Card title="Instructions" style={{ marginTop: 16 }}>
          <div dangerouslySetInnerHTML={{ __html: DOMPurify.sanitize(meal.instructions) }} />
        </Card>
      )}
    </div>
  );
}