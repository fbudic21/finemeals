import Title from 'antd/es/typography/Title';
import { useDispatch, useSelector } from 'react-redux';
import type { RootState } from '../redux/store';
import { Button, Col, message, Modal, Row, Space } from 'antd';
import { useEffect, useState } from 'react';
import { clearUserSuccessMessages, clearUserError, userRequest } from '../redux/dashboard/actions';
import { clearPreferencesSuccessMessage, getPreferencesRequest } from '../redux/preferences/actions';
import { codebooksRequest, clearCodebookError } from '../redux/codebooks/action';
import Spinner from '../components/Spinner';
import BasicInfoCard from '../components/profile/BasicInfoCard';
import DetailedInformationCard from '../components/profile/DetailedInformationCard';
import PreferencesCard from '../components/profile/PreferencesCard';
import LogWeightCard from '../components/profile/LogWeightCard';
import { useNavigate } from 'react-router-dom';
import { clearAuthState } from '../redux/login/loginActions';
import LogoutPopup from '../components/profile/LogoutPopup';
import DeactivateAccountPopup from '../components/profile/DeactivateAccountPopup';
import { deactivateAccountRequest } from '../redux/account/actions';

export default function ProfilePage() {
  const navigate = useNavigate();
  const dispatch = useDispatch();
  const { user, loading, error, showDetailsSavedMessage, showLoggedUserWeightMessage } = useSelector((state: RootState) => state.dashboard);
  const { codebooks, codebookLoading, codebookError } = useSelector((state: RootState) => state.codebooks);
  const { preferences, showPreferencesSaveSuccessMessage } = useSelector((state: RootState) => state.preferences);
  const [initialLoad, setInitialLoad] = useState(true);
  const [showLogoutPopup, setShowLogoutPopup] = useState(false);
  const [showDeleteAccountPopup, setShowDeleteAccountPopup] = useState(false);

  const fullName = `${user?.firstName ?? ''} ${user?.lastName ?? ''}`.trim().toLocaleUpperCase();

  useEffect(() => {
    if (!user) dispatch(userRequest());
  }, [user, dispatch]);

  useEffect(() => {
    if (initialLoad && !loading) {
      setInitialLoad(false);
    }
  }, [loading, initialLoad]);

  useEffect(() => {
    if (showLoggedUserWeightMessage) {
      message.success('Your weight has been saved!');
      dispatch(clearUserSuccessMessages());
    }
    if (showDetailsSavedMessage) {
      message.success('Your details have been saved!');
      dispatch(clearUserSuccessMessages());
    }
  }, [showDetailsSavedMessage, showLoggedUserWeightMessage, dispatch]);

  useEffect(() => {
    if (showPreferencesSaveSuccessMessage) {
      message.success('Your preferences have been saved!');
      dispatch(clearPreferencesSuccessMessage());
    }
  }, [showPreferencesSaveSuccessMessage, dispatch])

  useEffect(() => {
    if (error) {
      message.error(error.errorMessage);
      dispatch(clearUserError());
    }
    if (codebookError) {
      message.error(codebookError.errorMessage);
      dispatch(clearCodebookError());
    }
  }, [error, codebookError, dispatch]);

  useEffect(() => {
    if (!codebooks) {
      dispatch(codebooksRequest());
    }
  }, [codebooks, dispatch]);

  useEffect(() => {
    if (!preferences) {
      dispatch(getPreferencesRequest());
    }
  }, [preferences, dispatch]);

  const handleLogout = () => {
    setShowLogoutPopup(true);
  }

  const confirmLogout = () => {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
    dispatch(clearAuthState());
    navigate('/login');
  }

  const cancelLogout = () => {
    setShowLogoutPopup(false);
  }

  const handleDeactivateAccount = () => {
    setShowDeleteAccountPopup(true);
  }

  const confirmDeactivateAccount = () => {
    dispatch(deactivateAccountRequest());
    navigate('/login');
  }

  const cancelDeactivateAccount = () => {
    setShowDeleteAccountPopup(false);
  }

  if ((loading && initialLoad) || codebookLoading) {
    return <Spinner />
  }
  return (
    <div>
      <Modal open={showLogoutPopup} footer={null} onCancel={cancelLogout} centered>
        <LogoutPopup onConfirm={confirmLogout} onCancel={cancelLogout} />
      </Modal>
      <Modal open={showDeleteAccountPopup} footer={null} onCancel={cancelDeactivateAccount} centered>
        <DeactivateAccountPopup onConfirm={confirmDeactivateAccount} onCancel={cancelDeactivateAccount} />
      </Modal>

      <Row gutter={[16, 16]} align='middle' style={{ marginBottom: 24 }}>
        <Col xs={24} sm={12}>
          <Title level={3} style={{ margin: 0 }}>
            Hello {fullName}
          </Title>
        </Col>
        <Col xs={24} sm={12}>
          <Space style={{ width: '100%', justifyContent: 'flex-end' }} wrap>
            <Button danger onClick={handleDeactivateAccount}>Deactivate Account</Button>
            <Button type='primary' onClick={handleLogout}>Logout</Button>
          </Space>
        </Col>
      </Row>

      <Row gutter={[16, 16]}>
        <Col xs={24} md={12}> <BasicInfoCard user={user} /> </Col>
        <Col xs={24} md={12}> <DetailedInformationCard user={user} codebooks={codebooks} /> </Col>
      </Row>
      <Row gutter={[16, 16]} style={{ marginTop: 12 }}>
        <Col xs={24} md={12}> <PreferencesCard preferences={preferences} codebooks={codebooks} /> </Col>
        <Col xs={24} md={12}> <LogWeightCard /> </Col>
      </Row>
    </div>
  );
}