import { Button, Card, Form, Input, Typography, message } from 'antd';
import { LockOutlined, UserOutlined } from '@ant-design/icons';
import { useNavigate, Link } from 'react-router-dom';
import type { LoginRequestDTO } from '../types/dto/auth';
import { useDispatch, useSelector } from 'react-redux';
import { clearLoginError, loginRequest } from '../redux/login/loginActions';
import { useEffect } from 'react';
import type { RootState } from '../redux/store';

const { Title } = Typography;

export default function LoginPage() {
	const navigate = useNavigate();
	const dispatch = useDispatch();
	const { loading, success, error } = useSelector((state: RootState) => state.login);

	useEffect(() => {
		if (success) {
			navigate('/dashboard');
		}
	}, [success, navigate]);

	useEffect(() => {
		if (error) {
			message.error(error.errorMessage);
			dispatch(clearLoginError());
		}
	}, [error, dispatch]);

	const onFinish = async (values: LoginRequestDTO) => {
		dispatch(loginRequest(values));
	};

	return (
		<main style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: '100vh' }}>
			<Card style={{ width: 400 }}>
				<Title level={3} style={{ textAlign: 'center' }}>Login</Title>
				<Form layout="vertical" onFinish={onFinish}>
					<Form.Item name="username" label="Username" rules={[{ required: true, message: 'Please enter your username' }]}>
						<Input prefix={<UserOutlined />} placeholder="Username" />
					</Form.Item>
					<Form.Item name="password" label="Password" rules={[{ required: true, message: 'Please enter your password' }]}>
						<Input.Password prefix={<LockOutlined />} placeholder="Password" />
					</Form.Item>
					<Form.Item>
						<Button type="primary" htmlType="submit" block loading={loading}>Login</Button>
					</Form.Item>
					<div style={{ textAlign: 'center' }}>
						Don't have an account? <Link to="/register" color='primary'>Register</Link>
					</div>
					<div style={{ textAlign: 'center' }}>
						Forgot password? <Link to="/forgot-password" color='primary'>Reset Password</Link>
					</div>
				</Form>
			</Card>
		</main>
	);
}