import { Navigate, Outlet } from 'react-router-dom';
import type { RootState } from '../redux/store';
import { useSelector } from 'react-redux';

export default function ProtectedRoute() {
    const loginUser = useSelector((state: RootState) => state.login.user);

    return loginUser ? <Outlet /> : <Navigate to="/login" replace />;
}