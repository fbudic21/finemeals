import type React from "react";

const IconLabel = ({ icon, text }: { icon: React.ReactNode; text: string }) => (
    <span style={{ display: 'inline-flex', alignItems: 'center', gap: 6 }}>
        {icon}
        {text}
    </span>
);

export default IconLabel;