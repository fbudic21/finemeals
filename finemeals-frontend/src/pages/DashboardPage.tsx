import { Card, Col, message, Modal, Row, Statistic } from 'antd';
import { useDispatch, useSelector } from 'react-redux';
import type { RootState } from '../redux/store';
import { useEffect, useState } from 'react';
import { clearUserError, hasUpdatedAfterGenerationRequest, userRequest, userWeightHistoryRequest } from '../redux/dashboard/actions';
import Title from 'antd/es/typography/Title';
import {
  CalendarOutlined,
  AppstoreOutlined,
  SettingOutlined,
} from '@ant-design/icons';
import DetailsPopupComponent from '../components/DetailsPopupComponent';
import Spinner from '../components/Spinner';
import { getPreferencesRequest } from '../redux/preferences/actions';
import QuickActionCard from '../components/QuickActionCard';
import { Line } from '@ant-design/charts';
import dayjs from 'dayjs';

const getTextAfterMorning = (hour: number): string => {
  return hour < 18 ? 'Good afternoon' : 'Good evening';
}

const visuallyHidden: React.CSSProperties = {
  position: 'absolute',
  width: 1,
  height: 1,
  padding: 0,
  margin: -1,
  overflow: 'hidden',
  clip: 'rect(0, 0, 0, 0)',
  clipPath: 'inset(50%)',
  whiteSpace: 'nowrap',
  border: 0,
};

export default function DashboardPage() {
  const dispatch = useDispatch();
  const { userWeightHistory, hasUpdatedAfterGeneration, user, loading, error } = useSelector((state: RootState) => state.dashboard);
  const { preferences } = useSelector((state: RootState) => state.preferences);
  const [showDetailsPopup, setShowDetailsPopup] = useState(false);

  const hour = new Date().getHours();
  const timeOfDay = hour < 12 ? 'Good morning' : getTextAfterMorning(hour);
  const firstName = user?.firstName ?? '';

  useEffect(() => {
    if (!user) dispatch(userRequest());
    if (!preferences) dispatch(getPreferencesRequest());
    if (!userWeightHistory) dispatch(userWeightHistoryRequest());
    if (!hasUpdatedAfterGeneration) dispatch(hasUpdatedAfterGenerationRequest());
  }, [user, preferences, hasUpdatedAfterGeneration, userWeightHistory, dispatch]);

  useEffect(() => {
    if (error) {
      message.error(error.errorMessage);
      dispatch(clearUserError());
    }
  }, [error, dispatch]);

  useEffect(() => {
    if (user && preferences && (!user.height || !user.weight
      || !user.sex || !user.birthDate
      || !user.activityLevel || !user.goal
      || !preferences?.numberOfMeals)) {
      setShowDetailsPopup(true);
    }
  }, [user, preferences]);

  const quickActions = [
    { key: '/meal-plan', icon: <CalendarOutlined />, title: 'Weekly meal plan', desc: 'View or regenerate your week' },
    { key: '/meals-overview', icon: <AppstoreOutlined />, title: 'Browse meals', desc: 'Explore recipe suggestions' },
    { key: '/profile', icon: <SettingOutlined />, title: 'Preferences', desc: 'Diet, intolerances & goals' },
  ];

  if (loading) {
    return (<Spinner />)
  }
  return (
    <div>
      <Modal open={showDetailsPopup} footer={null} onCancel={() => setShowDetailsPopup(false)} centered>
        <DetailsPopupComponent onClose={() => setShowDetailsPopup(false)} />
      </Modal>

      <Title level={3} style={{ marginBottom: 4 }}>
        {timeOfDay}{firstName ? `, ${firstName}` : ''}
      </Title>

      <Row gutter={[16, 16]} style={{ marginBottom: 24, marginTop: 24 }}>
        <Col xs={24} md={8}>
          <Row gutter={[16, 16]}>
            <Col xs={12} md={24}>
              <Card style={{ height: '100%' }}>
                <Statistic
                  title="Current Weight"
                  value={user?.weight ?? '—'}
                  suffix={user?.weight ? 'kg' : ''}
                />
              </Card>
            </Col>
            <Col xs={12} md={24}>
              <Card style={{ height: '100%' }}>
                <Statistic
                  title="BMR"
                  value={user?.rmr ?? '-'}
                  suffix={user?.rmr ? "kcal" : ''}
                />
              </Card>
            </Col>
            <Col xs={24} md={24}>
              <Card>
                <Statistic
                  title="Daily Target"
                  value={user?.targetCalories ?? '-'}
                  suffix={user?.targetCalories ? 'kcal' : ''}
                />
              </Card></Col>
          </Row>
        </Col>

        <Col xs={24} md={16}>
          <Card title="Weight history" style={{ height: '100%' }}>
            {userWeightHistory?.userWeights && userWeightHistory.userWeights.length > 0 ? (
              <>
                <div aria-hidden="true">
                  <Line
                    data={userWeightHistory.userWeights.map((p) => ({
                      date: dayjs(p.date).format('DD.MM.YYYY.'),
                      weight: p.weight,
                    }))}
                    xField="date"
                    yField="weight"
                    height={240}
                    point={{ size: 4, shape: 'circle' }}
                    smooth
                  />
                </div>
                <table style={visuallyHidden}>
                  <caption>Weight history</caption>
                  <thead>
                    <tr><th>Date</th><th>Weight (kg)</th></tr>
                  </thead>
                  <tbody>
                    {userWeightHistory.userWeights.map((p, index) => (
                      <tr key={`${p.date}-${index}`}>
                        <td>{dayjs(p.date).format('DD.MM.YYYY.')}</td>
                        <td>{p.weight}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </>
            ) : (
              <div style={{ textAlign: 'center', padding: '60px 0', color: '#595959' }}>
                No weight history yet
              </div>
            )}
          </Card>
        </Col>
      </Row>

      <Row gutter={[16, 16]}>
        <Col xs={24} md={24}>
          <Card title="Quick actions" style={{ height: '100%' }}>
            {quickActions.map((a) => (
              <QuickActionCard
                key={a.key}
                navigateTo={a.key}
                icon={a.icon}
                title={a.title}
                description={a.desc}
              />
            ))}
          </Card>
        </Col>
      </Row>
    </div>
  );
}