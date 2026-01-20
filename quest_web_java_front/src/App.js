import React, { useState, useEffect } from 'react';
import './axiosConfig.js';
import axios from 'axios';
import { Layout, Menu, Avatar, Modal, Button } from 'antd';
import { BrowserRouter as Router, Routes, Route, Link,Navigate  } from 'react-router-dom';
import HomePage from './HomePage';
import AboutPage from './AboutPage';
import AccountPage from './AccountPage';
import MessagingPage from './MessagingPage';
import UserListPage from './UserListPage';
import LoginForm from './LoginForm';
import SignupForm from './SignupForm.js';

import {NotificationOutlined } from '@ant-design/icons';
import { BellOutlined } from '@ant-design/icons';
import NotificationsPage from './NotificationsPage.js';
import UserAddressPage from './UserAddressPage.js';

const { Header, Content, Footer } = Layout;

function App() {
  const [isModalVisible, setIsModalVisible] = useState(true);
  const [showLoginForm, setShowLoginForm] = useState(true);
  const [isLoggedIn, setIsLoggedIn] = useState(false);
  //const userProfileImageUrl = 'https://assets.afcdn.com/story/20180728/1294326_w1080h1080c1cx567cy383cxt0cyt0cxb1080cyb687.jpg';
  const [userRole, setUserRole] = useState(null);
  const [userProfileImageUrl, setUserProfileImageUrl] = useState(null);

  // const userProfileImageUrl =
  //   'https://assets.afcdn.com/story/20180728/1294326_w1080h1080c1cx567cy383cxt0cyt0cxb1080cyb687.jpg';

  useEffect(() => {
    fetchUserData();
    //localStorage.clear(); 
  }, []);

  const handleImageUrlChange = (imageUrl) => {
    imageUrl = localStorage.getItem('imageUrl')
    setUserProfileImageUrl(imageUrl);
  };

  const showModal = () => {
    setIsModalVisible(true);
  };

  const handleCancel = () => {
    setIsModalVisible(false);
  };

  const switchForm = () => {
    setShowLoginForm(!showLoginForm);
  };

  const handleLoginSuccess = () => {
    setIsLoggedIn(true);
    setIsModalVisible(false);
  };

  const fetchUserData = async () => {
    try {
      const response = await axios.get('/api/me');
      setUserRole(response.data.role);
      console.log(response.data)
    } catch (error) {
      console.error(error);
    }
  };

  return (
    <Router>
      <div>
        <Modal title={showLoginForm ? 'Connexion' : 'Inscription'} visible={isModalVisible} onCancel={handleCancel} footer={null}>
          {showLoginForm ? <LoginForm onLoginSuccess={handleLoginSuccess} /> : <SignupForm />}
          <Button type="link" onClick={switchForm}>
            {showLoginForm ? "Pas encore de compte ? S'inscrire" : 'Déjà un compte ? Se connecter'}
          </Button>
        </Modal>
      </div>
      <Layout className="layout">
        <Header>
          <div className="logo" />
          <Menu theme="dark" mode="horizontal" defaultSelectedKeys={['1']}>
            <Menu.Item key="1">
              <Link to="/homepage">Accueil</Link>
            </Menu.Item>
            <Menu.Item key="2" style={{ display: userRole === 'ROLE_ADMIN' ? 'none' : 'block'}}>
              <Link to="/about">À propos</Link>
            </Menu.Item>
           
            <Menu.Item key="4">
              <Link to="/message">Messagerie</Link>
            </Menu.Item>
            <Menu.Item key="6">
              <Link to="/users">Liste des Utilisateurs</Link>
            </Menu.Item>
            <Menu.Item key="7" style={{ display: userRole === 'ROLE_ADMIN' ? 'block' : 'none'}}>
              <Link to="/adresses">Liste des Adresses</Link>
            </Menu.Item>
            <Menu.Item key="5" style={{ marginLeft: 'auto' }}>
              <Link to="/account">
                <Avatar src={`http://localhost:8010/${userProfileImageUrl}`} style={{ marginRight: '10px' }} />
                Mon compte
              </Link>
            </Menu.Item>
            <Menu.Item key="8" icon={<BellOutlined />}>
             <Link to="/notifications"></Link>
            </Menu.Item>
          </Menu>
        </Header>
        <Content style={{ padding: '0 50px' }}>
          <Routes>
          <Route path="/" element={<Navigate to="/home" />} />
            <Route path="/homepage" element={<HomePage />}/>
            <Route path="/about" element={<AboutPage />} />
            <Route path="/account" element={<AccountPage  onImageUrlChange={handleImageUrlChange}/>} />
            <Route path="/message" element={<MessagingPage />} />
            <Route path="/users" element={<UserListPage />} />
            <Route path="/adresses" element={<UserAddressPage />} />
            <Route path="/notifications" element={<NotificationsPage />} />

          </Routes>


        </Content>
        <Footer style={{ textAlign: 'center' }}>TchateMe ©2023 By Claude</Footer>
      </Layout>
    </Router>
  );
}

export default App;
