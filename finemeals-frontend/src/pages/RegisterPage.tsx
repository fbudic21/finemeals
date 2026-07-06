import { Button, Card, Form, Input, message, Typography } from 'antd';
import { LockOutlined, MailOutlined, UserOutlined } from '@ant-design/icons';
import { useNavigate, Link } from 'react-router-dom';
import type { RegisterDTO } from '../types/dto/auth';
import { useDispatch, useSelector } from 'react-redux';
import type { RootState } from '../redux/store';
import { clearRegisterError, registerRequest } from '../redux/register/registerActions';
import { useEffect } from 'react';

const { Title } = Typography;

export default function RegisterPage() {
	const navigate = useNavigate();
	const dispatch = useDispatch();
	const { loading, success, error } = useSelector((state: RootState) => state.register);

	useEffect(() => {
		if (success) {
			navigate('/login');
		}
	}, [success, navigate]);

	useEffect(() => {
		if (error) {
			message.error(error.errorMessage);
			dispatch(clearRegisterError());
		}
	}, [error, dispatch]);

	const onFinish = async (values: RegisterDTO) => {
		dispatch(registerRequest(values));
	};

	return (
		<main style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: '100vh' }}>
			<Card style={{ width: 400 }}>
				<Title level={3} style={{ textAlign: 'center' }}>Register</Title>
				<Form layout="vertical" onFinish={onFinish}>
					<Form.Item name="firstName" label="First Name" rules={[{ required: true, message: 'Please enter your first name' }]}>
						<Input prefix={<UserOutlined />} placeholder="First Name" />
					</Form.Item>
					<Form.Item name="lastName" label="Last Name" rules={[{ required: true, message: 'Please enter your last name' }]}>
						<Input prefix={<UserOutlined />} placeholder="Last Name" />
					</Form.Item>
					<Form.Item name="email" label="Email" rules={[{ required: true, type: 'email', message: 'Please enter a valid email' }]}>
						<Input prefix={<MailOutlined />} placeholder="Email" />
					</Form.Item>
					<Form.Item name="username" label="Username" rules={[{ required: true, message: 'Please enter a username' }]}>
						<Input prefix={<UserOutlined />} placeholder="Username" />
					</Form.Item>
					<Form.Item name="password" label="Password" rules={[{ required: true, min: 6, message: 'Password must be at least 6 characters' }]}>
						<Input.Password prefix={<LockOutlined />} placeholder="Password" />
					</Form.Item>
					<Form.Item
						name="confirmPassword"
						label="Confirm Password"
						dependencies={['password']}
						rules={[
							{ required: true, message: 'Please confirm your password' },
							({ getFieldValue }) => ({
								validator(_, value) {
									if (!value || getFieldValue('password') === value) {
										return Promise.resolve();
									}
									return Promise.reject(new Error('Passwords do not match'));
								},
							}),
						]}
					>
						<Input.Password prefix={<LockOutlined />} placeholder="Confirm Password" />
					</Form.Item>
					<Form.Item>
						<Button type="primary" htmlType="submit" block loading={loading}>Register</Button>
					</Form.Item>
					<div style={{ textAlign: 'center' }}>
						Already have an account? <Link to="/login">Login</Link>
					</div>
				</Form>
			</Card>
		</main>
	);
}