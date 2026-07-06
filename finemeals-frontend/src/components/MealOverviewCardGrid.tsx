import { Card } from "antd";
import Text from "antd/es/typography/Text";

interface Props {
  readonly mealPictureUrl: string;
  readonly mealName: string;
  readonly onClick?: () => void;
}

export default function MealOverviewCardGrid(props: Props) {
  return (
    <Card
      hoverable
      onClick={props.onClick}
      onKeyDown={(e) => {
        if (e.key === 'Enter' || e.key === ' ') {
          e.preventDefault();
          props.onClick?.();
        }
      }}
      tabIndex={0}
      role="button"
      aria-label={props.mealName}
      style={{ height: '100%' }}
      styles={{ body: { padding: 12 } }}
      cover={
        <img
          src={props.mealPictureUrl}
          alt={props.mealName}
          style={{
            height: 'clamp(160px, 18vw, 280px)',
            objectFit: 'cover',
            width: '100%',
          }}
          onError={(e) => { (e.target as HTMLImageElement).style.visibility = 'hidden'; }}
        />
      }
    >
      <Text strong style={{ fontSize: 14, lineHeight: 1.3 }}>
        {props.mealName}
      </Text>
    </Card>
  );
}