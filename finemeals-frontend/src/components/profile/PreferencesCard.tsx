import { Button, Card, Descriptions, Form, InputNumber, Select, Tag } from "antd";
import type { CodebooksDTO } from "../../types/dto/codebooks";
import type { PreferencesDTO } from "../../types/dto/preferences";
import { CloseOutlined, CoffeeOutlined, EditOutlined, InfoCircleOutlined, LikeOutlined, SaveOutlined, WarningOutlined } from "@ant-design/icons";
import IconLabel from "../IconLabel";
import Text from "antd/es/typography/Text";
import { useDispatch } from "react-redux";
import { useEffect, useState } from "react";
import { setPreferencesRequest } from "../../redux/preferences/actions";

interface Props {
	readonly preferences: PreferencesDTO | null;
	readonly codebooks: CodebooksDTO | null;
}

export default function PreferencesCard({ preferences, codebooks }: Props) {
	const dispatch = useDispatch();
	const [editing, setEditing] = useState(false);
	const [form] = Form.useForm();

	const isIncomplete = !preferences?.numberOfMeals;

	useEffect(() => {
		if (preferences) {
			form.setFieldsValue({
				numberOfMeals: preferences.numberOfMeals,
				intolerances: preferences.intolerances,
				diet: preferences.diet
			});
		}
	}, [preferences, form]);

	const handleEdit = () => {
		form.setFieldsValue({
			numberOfMeals: preferences?.numberOfMeals,
			intolerances: preferences?.intolerances,
			diet: preferences?.diet
		});
		setEditing(true);
	};

	const handleSave = () => {
		form.validateFields().then(values => {
			dispatch(setPreferencesRequest(values));
			setEditing(false);
		});
	};

	const handleCancel = () => {
		form.resetFields();
		setEditing(false);
	};

	return (
		<Card
			title={<><InfoCircleOutlined /> Preferences & Intolerances</>}
			style={{ width: '100%', height: '100%' }}
			extra={
				<div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
					{isIncomplete && !editing && <Tag color="warning">Incomplete</Tag>}
					{editing ? (
						<>
							<Button size="small" type="primary" icon={<SaveOutlined />} onClick={handleSave}>
								Save
							</Button>
							<Button size="small" icon={<CloseOutlined />} onClick={handleCancel}>
								Cancel
							</Button>
						</>
					) : (
						<Button size="small" icon={<EditOutlined />} onClick={handleEdit}>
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
					<Form.Item name="intolerances" label="Intolerances" rules={[{ required: false }]}>
						<Select
							placeholder="Select your intolerances"
							mode='multiple'
							allowClear
							style={{ width: '100%' }}
							options={codebooks?.intolerances}
						/>
					</Form.Item>
					<Form.Item name="numberOfMeals" label="Number of Meals" rules={[{ required: true, message: 'Please enter number of meals' }]}>
						<InputNumber min={2} max={5} style={{ width: '100%' }} />
					</Form.Item>
					<Form.Item name="diet" label="Diet" rules={[{ required: false }]}>
						<Select
							placeholder="Select diet"
							style={{ width: '100%' }}
							allowClear
							options={codebooks?.diets}
						/>
					</Form.Item>
				</Form>
			) : (
				<Descriptions column={1} size="small">
					<Descriptions.Item label={<IconLabel icon={<WarningOutlined />} text="Intolerances" />}>
						{preferences?.intolerances?.length
							? preferences.intolerances
								.map(code => codebooks?.intolerances?.find(o => o.value === code)?.label ?? code)
								.join(', ')
							: <Text type='secondary'>-</Text>}
					</Descriptions.Item>
					<Descriptions.Item label={<IconLabel icon={<CoffeeOutlined />} text="Number of Meals" />}>
						{preferences?.numberOfMeals ?? <Text type='secondary'>-</Text>}
					</Descriptions.Item>
					<Descriptions.Item label={<IconLabel icon={<LikeOutlined />} text="Diet" />}>
						{preferences?.diet
							? (codebooks?.diets?.find(o => o.value === preferences.diet)?.label ?? preferences.diet)
							: <Text type='secondary'>-</Text>}
					</Descriptions.Item>
				</Descriptions>
			)}
		</Card>
	);
}