import { CalendarOutlined, DashboardOutlined, FontSizeOutlined, MenuFoldOutlined, MenuOutlined, MenuUnfoldOutlined, UserOutlined } from "@ant-design/icons";
import { Button, Drawer, Grid, Menu, Tooltip } from "antd";
import Layout, { Content, Footer, Header } from "antd/es/layout/layout";
import Sider from "antd/es/layout/Sider";
import { useState } from "react";
import { Outlet, useLocation, useNavigate } from "react-router-dom";
import { useAccessibility } from "./hooks/accessibilityHook";

const { useBreakpoint } = Grid;

export default function AppLayout() {
	const [collapsed, setCollapsed] = useState(false);
	const [drawerOpen, setDrawerOpen] = useState(false);
	const navigate = useNavigate();
	const location = useLocation();
	const screens = useBreakpoint();
	const { legibleFont, toggleLegibleFont } = useAccessibility();

	const isMobile = !screens.md;

	const menuItems = [
		{ key: "/dashboard", icon: <DashboardOutlined />, label: "Dashboard" },
		{ key: "/meal-plan", icon: <CalendarOutlined />, label: "Meal plan" },
		{ key: "/meals-overview", icon: <MenuOutlined />, label: "Meals" }
	]

	const menu = (
		<Menu
			theme="light"
			mode="inline"
			selectedKeys={[location.pathname]}
			onClick={(item) => {
				navigate(item.key);
				setDrawerOpen(false);
			}}
			items={menuItems}
		/>
	);

	return (
		<Layout style={{ minHeight: '100vh' }}>
			{!isMobile && (
				<Sider
					theme="light"
					collapsible
					collapsed={collapsed}
					trigger={null}
					style={{ position: 'sticky', top: 0, height: '100vh' }}
				>
					<div style={{ display: 'flex', justifyContent: 'center', padding: '24px', fontSize: '16px' }}>
						{collapsed ? "FiMe" : "FineMeals"}
					</div>
					{menu}
					<div style={{ marginTop: 'auto', display: 'flex', justifyContent: 'center', padding: '16px' }}>
						<Button
							type="text"
							aria-label={collapsed ? "Expand menu" : "Collapse menu"}
							icon={collapsed ? <MenuUnfoldOutlined /> : <MenuFoldOutlined />}
							onClick={() => setCollapsed(!collapsed)}
						/>
					</div>
				</Sider>
			)}

			{isMobile && (
				<Drawer
					placement="left"
					open={drawerOpen}
					onClose={() => setDrawerOpen(false)}
					styles={{ body: { padding: 0 } }}
					title="FineMeals"
				>
					{menu}
				</Drawer>
			)}

			<Layout>
				<Header style={{ position: 'sticky', zIndex: 1000, top: 0, background: "#fff", padding: '0 24px', display: 'flex', alignItems: 'center', width: '100%' }}>
					{isMobile && (
						<Button
							aria-label="Open menu"
							type="text"
							icon={<MenuUnfoldOutlined />}
							onClick={() => setDrawerOpen(true)}
							style={{ marginRight: 'auto' }}
						/>
					)}
					<div style={{ marginLeft: 'auto', display: 'flex', alignItems: 'center', gap: 16 }}>
						<Tooltip title="Toggle legible font">
							<Button
								aria-label="Toggle legible font"
								onClick={toggleLegibleFont}
								icon={<FontSizeOutlined style={{ fontSize: 18 }} />}
								style={{ border: 0, color: legibleFont ? '#1677ff' : undefined }}
							/>
						</Tooltip>
						<Tooltip title="Profile page">
							<Button
								aria-label="Profile page"
								onClick={() => navigate('/profile')}
								icon={<UserOutlined style={{ fontSize: 18 }} />} 
								style={{ border: 0 }}
							/>
						</Tooltip>
					</div>
				</Header>

				<Content style={{ padding: 24 }}>
					<Outlet />
				</Content>

				<Footer style={{ textAlign: 'center', fontSize: 12 }}>
					FineMeals © {new Date().getFullYear()} - Eat well, live well.
				</Footer>
			</Layout>
		</Layout>
	);
}
