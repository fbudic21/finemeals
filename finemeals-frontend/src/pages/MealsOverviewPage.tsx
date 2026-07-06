import { Card, Col, message, Pagination, Row, Form, Select, Button } from "antd";
import Title from "antd/es/typography/Title";
import { useDispatch, useSelector } from "react-redux";
import type { RootState } from "../redux/store";
import { QuestionCircleOutlined, SearchOutlined } from "@ant-design/icons";
import { useNavigate } from "react-router-dom";
import { useEffect, useState } from "react";
import { clearMealOverviewError, mealsOverviewRequest } from "../redux/mealOverview/action";
import MealOverviewCardGrid from "../components/MealOverviewCardGrid";
import Spinner from "../components/Spinner";
import { clearCodebookError, codebooksRequest } from "../redux/codebooks/action";
import { createCacheKey } from "../util/cacheUtil";

export default function MealsOverviewPage() {
	const dispatch = useDispatch();
	const navigate = useNavigate();
	const { cache, meals, mealsOverviewLoading, mealsOverviewError } = useSelector((state: RootState) => state.mealsOverview);
	const { codebooks, codebookLoading, codebookError } = useSelector((state: RootState) => state.codebooks);
	const [number, setNumber] = useState(9);
	const [currentPage, setCurrentPage] = useState(1);
	const [filterForm] = Form.useForm();
	const [appliedFilters, setAppliedFilters] = useState<{ intolerances: string[]; diet: string }>({
		intolerances: [],
		diet: ''
	});
	const offset = (currentPage - 1) * number;
	const currentKey = createCacheKey(offset, number, appliedFilters.intolerances.length ? appliedFilters.intolerances : [], appliedFilters.diet);
	const displayedMeals = cache[currentKey] ?? meals;

	useEffect(() => {
		if (codebookError) {
			message.error(codebookError.errorMessage);
			dispatch(clearCodebookError());
		}
	}, [codebookError, dispatch]);

	useEffect(() => {
		if (mealsOverviewError) {
			message.error(mealsOverviewError.errorMessage);
			dispatch(clearMealOverviewError());
		}
	}, [mealsOverviewError, dispatch]);

	useEffect(() => {
		if (!codebooks) {
			dispatch(codebooksRequest());
		}
	}, [codebooks, dispatch]);

	useEffect(() => {
		const offset = (currentPage - 1) * number;
		const cacheKey = createCacheKey(offset, number, appliedFilters.intolerances.length ? appliedFilters.intolerances : [], appliedFilters.diet);

		if (cache[cacheKey]) {
			return;
		}

		dispatch(mealsOverviewRequest({
			offset: offset,
			number: number,
			intolerances: appliedFilters.intolerances.length ? appliedFilters.intolerances : [],
			diet: appliedFilters.diet,
			cacheKey
		}));
	}, [currentPage, number, appliedFilters, cache, dispatch]);

	const handleSearch = () => {
		setCurrentPage(1);
		setAppliedFilters({
			intolerances: filterForm.getFieldValue('intolerances') ?? [],
			diet: filterForm.getFieldValue('diet') ?? ''
		});
	};

	if (mealsOverviewLoading || codebookLoading) {
		return <Spinner />
	};
	return (
		<div>
			<Title level={3} style={{ marginBottom: 24 }}>
				Meals
			</Title>

			<Row gutter={[16, 16]} style={{ marginBottom: 16 }}>
				<Col xs={24}>
					<Card title={<><QuestionCircleOutlined /> Search parameters</>}>
						<Form form={filterForm} layout="vertical" onFinish={handleSearch}>
							<Row gutter={[16, 16]} align="bottom">
								<Col xs={24} md={10}>
									<Form.Item name="intolerances" label="Intolerances" style={{ marginBottom: 0 }}>
										<Select
											placeholder="Select your intolerances"
											mode="multiple"
											allowClear
											options={codebooks?.intolerances}
										/>
									</Form.Item>
								</Col>
								<Col xs={24} md={10}>
									<Form.Item name="diet" label="Diet" style={{ marginBottom: 0 }}>
										<Select
											placeholder="Select diet"
											allowClear
											options={codebooks?.diets}
										/>
									</Form.Item>
								</Col>
								<Col xs={24} md={4}>
									<Button type="primary" htmlType="submit" icon={<SearchOutlined />} block>
										Search
									</Button>
								</Col>
							</Row>
						</Form>
					</Card>
				</Col>
			</Row>
			<Row gutter={[16, 16]} style={{ marginTop: 16 }}>
				{displayedMeals?.results?.map((meal) => (
					<Col key={meal.id} xs={24} sm={12} lg={8}>
						<MealOverviewCardGrid
							mealPictureUrl={meal.image}
							mealName={meal.title}
							onClick={() => navigate(`/meals/${meal.id}`)}
						/>
					</Col>
				))}
			</Row>
			<Pagination
				style={{ marginTop: 16 }}
				align="center"
				current={currentPage}
				pageSize={number}
				total={displayedMeals?.totalResults ?? 0}
				showSizeChanger
				pageSizeOptions={[6, 9, 12, 15]}
				onChange={(page, size) => {
					setCurrentPage(page);
					setNumber(size);
				}}
			/>
		</div>
	);
}