import { combineReducers, configureStore } from '@reduxjs/toolkit';
import createSagaMiddleware from 'redux-saga';
import { loginReducer } from './login/loginReducer';
import { watchLoginSaga } from './login/loginSagas';
import { dashboardReducer } from './dashboard/reducer';
import { watchDashboardSaga } from './dashboard/sagas';
import { registerReducer } from './register/registerReducer';
import { watchRegisterSaga } from './register/registerSaga';
import { resetPasswordReducer } from './resetPassword/resetPasswordReducer';
import { watchResetPasswordSaga } from './resetPassword/resetPasswordSaga';
import { watchPreferencesSaga } from './preferences/sagas';
import { codebooksReducer } from './codebooks/reducer';
import { watchCodebooksSaga } from './codebooks/sagas';
import { watchMealsOverviewSaga } from './mealOverview/sagas';
import { mealsOverviewReducer } from './mealOverview/reducer';
import { preferencesReducer } from './preferences/reducer';
import { CLEAR_AUTH_STATE } from './login/loginActions';
import { mealPlanReducer } from './mealPlan/reducer';
import { watchMealPlanSaga } from './mealPlan/saga';
import { mealDetailsReducer } from './mealDetails/reducer';
import { watchMealDetailsSaga } from './mealDetails/saga';
import { deactivateAccountReducer } from './account/reducer';
import { watchDeactivateAccountSaga } from './account/saga';

const sagaMiddleware = createSagaMiddleware();

const appReducer = combineReducers({
    login: loginReducer,
    mealPlan: mealPlanReducer,
    register: registerReducer,
    dashboard: dashboardReducer,
    codebooks: codebooksReducer,
    preferences: preferencesReducer,
    mealDetails: mealDetailsReducer,
    resetPassword: resetPasswordReducer,
    mealsOverview: mealsOverviewReducer,
    deactivateAccount: deactivateAccountReducer
});

const rootReducer = (
    state: ReturnType<typeof appReducer> | undefined,
    action: Parameters<typeof appReducer>[1]
) => {
    if (action.type === CLEAR_AUTH_STATE) {
        state = undefined;
    }
    return appReducer(state, action);
}

export const store = configureStore({
    reducer: rootReducer,
    middleware: (getDefaultMiddleware) =>
        getDefaultMiddleware({ thunk: false }).concat(sagaMiddleware),
});

sagaMiddleware.run(watchLoginSaga);
sagaMiddleware.run(watchMealPlanSaga);
sagaMiddleware.run(watchRegisterSaga);
sagaMiddleware.run(watchDashboardSaga);
sagaMiddleware.run(watchCodebooksSaga);
sagaMiddleware.run(watchPreferencesSaga);
sagaMiddleware.run(watchMealDetailsSaga);
sagaMiddleware.run(watchResetPasswordSaga);
sagaMiddleware.run(watchMealsOverviewSaga);
sagaMiddleware.run(watchDeactivateAccountSaga);

export type RootState = ReturnType<typeof store.getState>;
export type AppDispatch = typeof store.dispatch;