import { Button } from "antd";
import Title from "antd/es/typography/Title";

interface Props {
	readonly onConfirm: () => void;
	readonly onCancel: () => void;
}

export default function LogoutPopup({ onConfirm, onCancel }: Props) {
	return (
		<div style={{ width: '100%', height: '100%' }}>
      <Title level={5} style={{ marginTop: 0 }}>Logout</Title>

      <div style={{ marginTop: 16, display: 'flex', gap: 8 }}>
        <Button type="primary" onClick={() => onConfirm()}>
          Confirm
        </Button>
        <Button onClick={() => onCancel()}>
          Cancel
        </Button>
      </div>
    </div>
	);
}