import Title from 'antd/es/typography/Title';
import { Button, Col, Empty, Modal, Row, message } from 'antd';
import { ScheduleOutlined } from '@ant-design/icons';
import { useEffect, useState } from 'react';
import Spinner from '../components/Spinner';
import type { RootState } from '../redux/store';
import { useDispatch, useSelector } from 'react-redux';
import { generateMealPlanRequest, mealPlanClearError, mealPlanRequest, replaceMealRequest } from '../redux/mealPlan/action';
import DetailsPopupComponent from '../components/DetailsPopupComponent';
import RegenerateMealPlan from '../components/RegenerateMealPlan';
import MealPlanDayCard from '../components/MealPlanDayCard';
import { hasUpdatedAfterGenerationRequest } from '../redux/dashboard/actions';

export default function MealPlanPage() {
  const dispatch = useDispatch();
  const { hasUpdatedAfterGeneration, user } = useSelector((state: RootState) => state.dashboard);
  const { preferences } = useSelector((state: RootState) => state.preferences);
  const { mealPlan, mealPlanLoading, mealPlanError, replaceMealLoading } = useSelector((state: RootState) => state.mealPlan);
  const [replacingKey, setReplacingKey] = useState<string | null>(null);
  const [showDetailsPopup, setShowDetailsPopup] = useState(false);
  const [showMealPlanRegenerationPopup, setShowMealPlanRegenerationPopup] = useState(false);
  const [disableGenerationButton, setDisableGenerationButton] = useState(true);

  useEffect(() => {
    dispatch(hasUpdatedAfterGenerationRequest());
  }, [dispatch])

  useEffect(() => {
    if (hasUpdatedAfterGeneration?.isLastUpdateAfterGeneratingMealPlan === true) {
      setShowMealPlanRegenerationPopup(true);
    }
  }, [hasUpdatedAfterGeneration])

  useEffect(() => {
    if (!mealPlan) dispatch(mealPlanRequest());
  }, [mealPlan, dispatch]);

  useEffect(() => {
    if (mealPlanError) {
      message.error(mealPlanError.errorMessage);
      dispatch(mealPlanClearError());
    }
  }, [mealPlanError, dispatch]);

  useEffect(() => {
    if (!replaceMealLoading) setReplacingKey(null);
  }, [replaceMealLoading])

  useEffect(() => {
    if (user && preferences && (!user.height || !user.weight
      || !user.sex || !user.birthDate
      || !user.activityLevel || !user.goal
      || !preferences.numberOfMeals)) {
      setShowDetailsPopup(true);
    } else {
      setDisableGenerationButton(false);
    }
  }, [user, preferences]);

  const days = mealPlan?.days ?? [];

  const handleReplace = (mealId: number, mealType: string, day: string) => {
    setReplacingKey(`${mealType}-${mealId}-${day}`)
    dispatch(replaceMealRequest({
      mealId: mealId,
      mealTypeGroup: mealType,
      date: day
    }
    ));
  };

  const handleMealPlanGeneration = () => {
    dispatch(generateMealPlanRequest());
  }

  if (mealPlanLoading) {
    return <Spinner />;
  }
  return (
    <div>
      <Modal open={showDetailsPopup} footer={null} onCancel={() => setShowDetailsPopup(false)} centered>
        <DetailsPopupComponent onClose={() => setShowDetailsPopup(false)} />
      </Modal>
      <Modal open={showMealPlanRegenerationPopup} footer={null} onCancel={() => setShowMealPlanRegenerationPopup(false)} centered>
        <RegenerateMealPlan onClose={() => setShowMealPlanRegenerationPopup(false)} />
      </Modal>

      <Row justify="space-between" align="middle" style={{ marginBottom: 24 }}>
        <Title level={3} style={{ margin: 0 }}>Your Weekly Meal Plan</Title>
        <Button disabled={disableGenerationButton} type="primary" icon={<ScheduleOutlined />} onClick={() => handleMealPlanGeneration()}>
          Generate Plan
        </Button>
      </Row>

      {days.length === 0 ? (
        <Empty description="No meal plan yet. Generate one to get started." />
      ) : (
        <Row gutter={[16, 16]}>
          {days.map((day) => (
            <Col key={day.date} xs={24} md={12} lg={8}>
              <MealPlanDayCard day={day} replacingKey={replacingKey} onReplace={handleReplace}/>
            </Col>
          ))}
        </Row>
      )}
    </div>
  );
}