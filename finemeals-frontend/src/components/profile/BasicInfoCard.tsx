import { Card, Descriptions } from "antd";
import type { UserDTO } from "../../types/dto/user";
import { MailOutlined, UserOutlined } from "@ant-design/icons";
import IconLabel from "../IconLabel";
import Text from "antd/es/typography/Text";

export default function BasicInfoCard({ user }: {readonly user: UserDTO | null }) {
	return (
		<Card title={<><UserOutlined /> Basic Information</>} style={{ height: '100%' }}>
			<Descriptions column={1} size="small">
				<Descriptions.Item label={<IconLabel icon={<UserOutlined />} text="Username" />}>
					{user?.username ?? <Text type="secondary">-</Text>}
				</Descriptions.Item>
				<Descriptions.Item label={<IconLabel icon={<MailOutlined />} text="Email" />}>
					{user?.email ?? <Text type="secondary">-</Text>}
				</Descriptions.Item>
				<Descriptions.Item label={<IconLabel icon={<UserOutlined />} text="First Name" />}>
					{user?.firstName ?? <Text type="secondary">-</Text>}
				</Descriptions.Item>
				<Descriptions.Item label={<IconLabel icon={<UserOutlined />} text="Last Name" />}>
					{user?.lastName ?? <Text type="secondary">-</Text>}
				</Descriptions.Item>
			</Descriptions>
		</Card>
	);
}