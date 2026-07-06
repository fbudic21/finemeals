import { DashboardOutlined, SaveOutlined } from "@ant-design/icons";
import { Button, Card, Form, InputNumber } from "antd";
import { useDispatch } from "react-redux";
import { updateUserWeightRequest } from "../../redux/dashboard/actions";

export default function LogWeightCard() {
	const dispatch = useDispatch();
	const [form] = Form.useForm();

	const handleSave = () => {
		form.validateFields().then(values => {
			dispatch(updateUserWeightRequest(values));
			form.setFieldsValue({ weight: undefined });
		});
	};

	return (
		<Card
			title={<><DashboardOutlined /> Log Weight Changes </>}
			style={{ width: '100%', height: '100%' }}
		>
			<Form
				form={form}
				layout='vertical'
				size='middle'
				onFinish={handleSave}
			>
				<Form.Item name="weight" label="Weight (kg)" rules={[{ required: true, message: 'Please enter your weight' }]}>
					<InputNumber min={20} max={500} style={{ width: '100%' }} placeholder="e.g. 70" />
				</Form.Item>
				<Button style={{ width: '100%' }} type='primary' htmlType='submit' icon={<SaveOutlined />}>
					Save weight
				</Button>
			</Form>
		</Card>
	);
}