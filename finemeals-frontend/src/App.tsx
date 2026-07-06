import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import AppLayout from './AppLayout';
import ProtectedRoute from './components/ProtectedRoute';
import { lazy, Suspense } from 'react';
import { AccessibilityProvider } from './context/AccessibilityContext';
import { ConfigProvider } from 'antd';
import { useAccessibility } from './hooks/accessibilityHook';

const LoginPage = lazy(() => import('./pages/LoginPage'));
const RegisterPage = lazy(() => import('./pages/RegisterPage'));
const ForgotPasswordPage = lazy(() => import('./pages/ForgotPasswordReset'));

const MealsOverviewPage = lazy(() => import('./pages/MealsOverviewPage'));
const MealDetailsPage = lazy(() => import('./pages/MealDetailsPage'));
const DashboardPage = lazy(() => import('./pages/DashboardPage'));
const MealPlanPage = lazy(() => import('./pages/MealPlanPage'));
const ProfilePage = lazy(() => import('./pages/ProfilePage'));

function ThemedApp() {
  const { legibleFont } = useAccessibility();

  return (
    <ConfigProvider
      theme={{
        token: {
          fontFamily: legibleFont ? "'Atkinson Hyperlegible', sans-serif" : undefined,
          colorText: "#1f1f1f",
          colorTextSecondary: "#434343",
          colorBorder: "#8c8c8c",
          colorPrimary: "#0050b3",
          colorTextPlaceholder: "#595959",
          colorLink: "#0050b3",
          linkDecoration: "underline"
        },
        components: {
          Descriptions: {
            colorTextTertiary: "#1f1f1f",
          },
        }
      }}
    >
      <BrowserRouter>
        <Suspense fallback={<div>Loading...</div>}>
          <Routes>  
            <Route path="/login" element={<LoginPage />} />
            <Route path="/register" element={<RegisterPage />} />
            <Route path="/forgot-password" element={<ForgotPasswordPage />} />

            <Route element={<ProtectedRoute />}>
              <Route element={<AppLayout />}>
                <Route path="/meals-overview" element={<MealsOverviewPage />} />
                <Route path="/meals/:id" element={<MealDetailsPage />} />
                <Route path="/dashboard" element={<DashboardPage />} />
                <Route path="/meal-plan" element={<MealPlanPage />} />
                <Route path="/profile" element={<ProfilePage />} />
              </Route>
            </Route>
            <Route path="*" element={<Navigate to="/login" />} />
          </Routes>
        </Suspense>
      </BrowserRouter>
    </ConfigProvider>
  )
}

export default function App() {
  return (
    <AccessibilityProvider>
      <ThemedApp />
    </AccessibilityProvider>
  );
}