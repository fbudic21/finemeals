import { Button, Card, Form, Input, Typography, message } from 'antd';
import { MailOutlined, LockOutlined, NumberOutlined } from '@ant-design/icons';
import { useState, useEffect } from 'react';
import {
	clearResetPasswordError,
	clearResetPasswordSuccess,
	clearSendResetPasswordEmailError,
	clearSendSuccess,
	resetPasswordRequest,
	sendResetPasswordEmailRequest
} from '../redux/resetPassword/resetPasswordActions';
import { useDispatch, useSelector } from 'react-redux';
import { useNavigate } from 'react-router-dom';
import type { RootState } from '../redux/store';

const { Title, Text } = Typography;

export default function ForgotPasswordPage() {
	const [form] = Form.useForm();
	const [codeSent, setCodeSent] = useState(false);
	const [lockedEmail, setLockedEmail] = useState('');
	const dispatch = useDispatch();
	const navigate = useNavigate();
	const { loading, sendSuccess, sendError, resetSuccess, resetError } = useSelector(
		(state: RootState) => state.resetPassword
	);

	useEffect(() => {
		if (sendSuccess) {
			setCodeSent(true);
			message.success('Reset code sent to your email!');
			dispatch(clearSendSuccess());
		}
	}, [sendSuccess, dispatch]);

	useEffect(() => {
		if (sendError) {
			message.error(sendError);
			dispatch(clearSendResetPasswordEmailError());
		}
	}, [sendError, dispatch]);

	useEffect(() => {
		if (resetSuccess) {
			message.success('Password changed successfully!');
			dispatch(clearResetPasswordSuccess());
			navigate('/login');
		}
	}, [resetSuccess, navigate, dispatch]);

	useEffect(() => {
		if (resetError) {
			message.error(resetError.errorMessage);
			dispatch(clearResetPasswordError());
		}
	}, [resetError, dispatch]);

	const onSendCode = (values: { email: string }) => {
		setLockedEmail(values.email);
		dispatch(sendResetPasswordEmailRequest(values.email));
	};

	const onChangePassword = (values: { code: string; newPassword: string }) => {
		dispatch(resetPasswordRequest({ email: lockedEmail, code: values.code, newPassword: values.newPassword }));
	};

	return (
		<main style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: '100vh' }}>
			<Card style={{ width: 400 }}>
				<Title level={3} style={{ textAlign: 'center' }}>Reset Password</Title>

				{codeSent ? (
					<Form layout="vertical" form={form} onFinish={onChangePassword}>
						<Text type="secondary" style={{ display: 'block', marginBottom: 16 }}>
							A 6-digit code was sent to <strong>{lockedEmail}</strong>. Enter it below along with your new password.
						</Text>

						<Form.Item
							name="code"
							label="Reset Code"
							rules={[
								{ required: true, message: 'Please enter the reset code' },
								{ len: 6, message: 'Code must be 6 digits' },
								{ pattern: /^\d+$/, message: 'Code must contain only digits' },
							]}
						>
							<Input prefix={<NumberOutlined />} placeholder="6-digit code" maxLength={6} />
						</Form.Item>

						<Form.Item
							name="newPassword"
							label="New Password"
							rules={[
								{ required: true, message: 'Please enter your new password' },
								{ min: 6, message: 'Password must be at least 6 characters' },
							]}
						>
							<Input.Password prefix={<LockOutlined />} placeholder="New password" />
						</Form.Item>

						<Form.Item
							name="repeatPassword"
							label="Repeat New Password"
							dependencies={['newPassword']}
							rules={[
								{ required: true, message: 'Please repeat your new password' },
								({ getFieldValue }) => ({
									validator(_, value) {
										if (!value || getFieldValue('newPassword') === value) {
											return Promise.resolve();
										}
										return Promise.reject(new Error('Passwords do not match'));
									},
								}),
							]}
						>
							<Input.Password prefix={<LockOutlined />} placeholder="Repeat new password" />
						</Form.Item>

						<Form.Item>
							<Button type="primary" htmlType="submit" block loading={loading}>
								Change Password
							</Button>
						</Form.Item>

						<div style={{ textAlign: 'center' }}>
							<Button
								loading={loading}
								type="link"
								size="small"
								onClick={() => {
									setCodeSent(false);
									setLockedEmail('');
									form.resetFields();
								}}
							>
								Use a different email
							</Button>
						</div>
					</Form>
				) : (
					<Form layout="vertical" onFinish={onSendCode}>
						<Text type="secondary" style={{ display: 'block', marginBottom: 16 }}>
							Enter your email address and we'll send you a reset code.
						</Text>
						<Form.Item
							name="email"
							label="Email"
							rules={[
								{ required: true, message: 'Please enter your email' },
								{ type: 'email', message: 'Please enter a valid email' },
							]}
						>
							<Input prefix={<MailOutlined />} placeholder="Email" />
						</Form.Item>
						<Form.Item>
							<Button type="primary" htmlType="submit" block loading={loading}>
								Send Reset Code
							</Button>
						</Form.Item>
					</Form>
				)}
			</Card>
		</main>
	);
}