import { Spin } from "antd"

const Spinner = () => {
    return (
        <div style={{ display: 'flex', justifyContent: 'center', padding: 64 }}>
            <Spin size="large" description="Loading data" />
        </div>
    )
}

export default Spinner;