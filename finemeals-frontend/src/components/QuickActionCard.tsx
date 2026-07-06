import { ArrowRightOutlined } from "@ant-design/icons";
import { Button } from "antd";
import Text from "antd/es/typography/Text";
import type { ReactNode } from "react";
import { useNavigate } from "react-router-dom";

interface Props {
  readonly navigateTo: string;
  readonly icon: ReactNode;
  readonly title: string,
  readonly description: string;
}

export default function QuickActionCard({ navigateTo, icon, title, description }: Props) {
  const navigate = useNavigate();

  return (
    <Button
      onClick={() => navigate(navigateTo)}
      block
      style={{
        display: 'flex',
        alignItems: 'center',
        gap: 16,
        height: 'auto',
        padding: '14px 12px',
        marginBottom: 8,
        textAlign: 'left',
      }}
    >
      <span style={{ fontSize: 22, color: 'orange', display: 'inline-flex' }}>{icon}</span>
      <div style={{ flex: 1, minWidth: 0 }}>
        <Text strong>{title}</Text>
        <br />
        <Text type="secondary" style={{ fontSize: 12 }}>{description}</Text>
      </div>
      <ArrowRightOutlined style={{ color: 'slategray' }} />
    </Button>
  );
}