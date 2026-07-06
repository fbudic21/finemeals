import { useDispatch } from "react-redux";
import type { CodebooksDTO } from "../../types/dto/codebooks";
import type { UserDTO } from "../../types/dto/user";
import { useState } from "react";
import { Button, Card, DatePicker, Descriptions, Form, InputNumber, Select, Tag } from "antd";
import IconLabel from "../IconLabel";
import { CalendarOutlined, CloseOutlined, ColumnHeightOutlined, DashboardOutlined, EditOutlined, ManOutlined, SaveOutlined, ThunderboltOutlined } from "@ant-design/icons";
import { sexLabels } from "../../types/records";
import Text from "antd/es/typography/Text";
import dayjs from "dayjs";
import { updateUserDetailsRequest } from "../../redux/dashboard/actions";

interface Props {
	readonly user: UserDTO | null;
	readonly codebooks: CodebooksDTO | null;
}

export default function DetailedInformationCard({ user, codebooks }: Props) {
	const [form] = Form.useForm();
	const dispatch = useDispatch();
	const [editing, setEditing] = useState(false);

	const isIncomplete = !user?.height || !user?.weight || !user?.sex || !user.birthDate || !user.activityLevel || !user.goal;

	const handleEdit = () => {
		form.setFieldsValue({
			sex: user?.sex,
			activityLevel: user?.activityLevel,
			birthDate: user?.birthDate ? dayjs(user.birthDate, 'DD.MM.YYYY.') : null,
			height: user?.height,
			weight: user?.weight,
			goal: user?.goal
		});
		setEditing(true);
	};

	const handleSave = () => {
		form.validateFields().then(values => {
			dispatch(updateUserDetailsRequest({
				...values,
				birthDate: values.birthDate ? values.birthDate.format('DD.MM.YYYY.') : null
			}));
			setEditing(false);
		});
	};

	const handleCancel = () => {
		form.resetFields();
		setEditing(false);
	};

	return (
		<Card
			title={<><DashboardOutlined /> Detailed Information</>}
			style={{ height: '100%' }}
			extra={
				<div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
					{isIncomplete && !editing && <Tag color="warning">Incomplete</Tag>}
					{editing ? (
						<>
							<Button
								size="small"
								type="primary"
								icon={<SaveOutlined />}
								onClick={handleSave}
							>
								Save
							</Button>
							<Button
								size="small"
								icon={<CloseOutlined />}
								onClick={handleCancel}
							>
								Cancel
							</Button>
						</>

					) : (
						<Button
							size="small"
							icon={<EditOutlined />}
							onClick={handleEdit}
						>
							Edit
						</Button>
					)}
				</div>
			}
		>
			{editing ? (
				<Form
					form={form}
					layout="vertical"
					size="small"
					labelCol={{ xs: { span: 24 }, sm: { span: 8 } }}
					wrapperCol={{ xs: { span: 24 }, sm: { span: 16 } }}
					labelAlign='left'
				>
					<Form.Item name="sex" label="Sex" rules={[{ required: true, message: 'Please select your sex' }]}>
						<Select
							placeholder="Select sex"
							options={[
								{ value: 'MALE', label: 'Male' },
								{ value: 'FEMALE', label: 'Female' }
							]}
						>
						</Select>
					</Form.Item>

					<Form.Item name="activityLevel" label="Activity Level" rules={[{ required: true, message: 'Please select your activity level' }]}>
						<Select
							placeholder="Select activity level"
							options={codebooks?.activityLevels}
						>
						</Select>
					</Form.Item>

					<Form.Item name="birthDate" label="Date of Birth" rules={[{ required: true, message: 'Please select your date of birth' }]}>
						<DatePicker
							format='DD.MM.YYYY.'
							style={{ width: '100%' }}
							disabledDate={(current) => current && current > dayjs().endOf('day')}
						/>
					</Form.Item>

					<Form.Item name="height" label="Height (cm)" rules={[{ required: true, message: 'Please enter your height' }]}>
						<InputNumber min={50} max={300} style={{ width: '100%' }} placeholder="e.g. 175" />
					</Form.Item>

					<Form.Item name="weight" label="Weight (kg)" rules={[{ required: true, message: 'Please enter your weight' }]}>
						<InputNumber min={20} max={500} style={{ width: '100%' }} placeholder="e.g. 70" />
					</Form.Item>

					<Form.Item name="goal" label="Goal" rules={[{ required: true, message: 'Please enter your goal' }]}>
						<Select
							placeholder="Select your goal"
							options={codebooks?.goals}
						>
						</Select>
					</Form.Item>
				</Form>
			) : (
				<Descriptions column={1} size="small">
					<Descriptions.Item label={<IconLabel icon={<ManOutlined />} text="Sex" />} >
						{user?.sex ? sexLabels[user.sex] : <Text type='secondary'>-</Text>}
					</Descriptions.Item>
					<Descriptions.Item label={<IconLabel icon={<ThunderboltOutlined />} text="Activity Level" />} >
						{user?.activityLevel
							? (codebooks?.activityLevels?.find(al => al.value === user.activityLevel)?.label ?? user.activityLevel)
							: <Text type='secondary'>-</Text>}
					</Descriptions.Item>
					<Descriptions.Item label={<IconLabel icon={<CalendarOutlined />} text="Date of Birth" />} >
						{user?.birthDate ?? <Text type='secondary'>-</Text>}
					</Descriptions.Item>
					<Descriptions.Item label={<IconLabel icon={<ColumnHeightOutlined />} text="Height" />} >
						{user?.height ?? <Text type='secondary'>-</Text>}
					</Descriptions.Item>
					<Descriptions.Item label={<IconLabel icon={<DashboardOutlined />} text="Weight" />} >
						{user?.weight ?? <Text type='secondary'>-</Text>}
					</Descriptions.Item>
					<Descriptions.Item label={<IconLabel icon={<DashboardOutlined />} text="Goal" />} >
						{user?.goal
							? (codebooks?.goals?.find(g => g.value === user.goal)?.label ?? user.goal)
							: <Text type='secondary'>-</Text>}
					</Descriptions.Item>
				</Descriptions>
			)}
		</Card>
	);
}