import { Button } from "antd";
import Text from "antd/es/typography/Text";
import Title from "antd/es/typography/Title";

interface Props {
	readonly onConfirm: () => void;
	readonly onCancel: () => void;
}

export default function DeactivateAccountPopup({ onConfirm, onCancel }: Props) {
	return (
		<div style={{ width: '100%', height: '100%' }}>
			<Title level={5} style={{ marginTop: 0 }}>Delete Account</Title>
			<div style={{ textAlign: 'justify' }}>
				<Text>
					Are you sure you want to deactivate your account? You can reactivate it by
					logging in within 30 days. After 30 days without login, your data will be <b>permanently deleted</b>.
				</Text>
			</div>

			<div style={{ marginTop: 16, display: 'flex', gap: 8 }}>
				<Button onClick={onCancel}>
					Cancel
				</Button>
				<Button type="primary" danger onClick={onConfirm}>
					Confirm
				</Button>
			</div>
		</div>
	);
}