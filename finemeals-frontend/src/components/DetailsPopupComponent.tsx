import { Button } from 'antd';
import Text from 'antd/es/typography/Text';
import Title from 'antd/es/typography/Title';
import { useNavigate } from 'react-router-dom';

interface Props {
  readonly onClose: () => void;
}

export default function DetailsPopupComponent({ onClose }: Props) {
  const navigate = useNavigate();

  return (
    <div style={{ width: '100%', height: '100%' }}>
      <Title level={5} style={{ marginTop: 0 }}>Update your details!</Title>
      <Text>Update your detailed information so you can use the full extent of the application functionalities.</Text>

      <div style={{ marginTop: 16, display: 'flex', gap: 8 }}>
        <Button type='primary' onClick={() => { onClose(); navigate('/profile'); }}>
          Update
        </Button>
        <Button type='default' onClick={onClose}>
          Some other time
        </Button>
      </div>
    </div>
  );
}