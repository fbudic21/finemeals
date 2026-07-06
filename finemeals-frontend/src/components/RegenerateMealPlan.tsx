import { Button } from 'antd';
import Text from 'antd/es/typography/Text';
import Title from 'antd/es/typography/Title';

interface Props {
  readonly onClose: () => void;
}

export default function RegenerateMealPlan({ onClose }: Props) {

  return (
    <div style={{ width: '100%', height: '100%' }}>
      <Title level={5} style={{ marginTop: 0 }}>Regenerate Your Meal Plan!</Title>
      <Text>You have updated your preferences/information after your last meal plan generation.</Text>

      <div style={{ marginTop: 16, display: 'flex', gap: 8 }}>
        <Button type='default' onClick={onClose}>
          OK
        </Button>
      </div>
    </div>
  );
}