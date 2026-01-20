import React, { useState } from 'react';
import axios from 'axios';
import { Typography, Button, Space, Row, Col, message, Modal, Form, Input, Divider } from 'antd';
import { MessageOutlined, LoginOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import backgroundImage from './images/background.png';


const { Title, Paragraph } = Typography;

function HomePage(props) {
  const [isModalVisible, setIsModalVisible] = useState(false);
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false); 
  const navigate = useNavigate(); 
  const [load, setLoad] = useState(false); 

    const handleStartChatting = () => {
   navigate('/users'); 
  };


  const handleCancel = () => {
    setIsModalVisible(false);
  };

  const homePageStyle = {
    backgroundImage: `url(${backgroundImage})`,
    backgroundSize: 'cover',
    backgroundPosition: 'center',
  };

  const contentWrapperStyle = {
    backgroundColor: 'rgba(255, 255, 255, 0.8)',
    padding: '2rem',
    borderRadius: '1rem',
  };

  const register = async (username, password) => {

    try {
      setLoading(true);
      await axios.post('http://localhost:8090/api/register', { username, password });
      message.success('Inscription réussie');
      setLoading(false);
    } catch (error) {
      message.error("Erreur lors de l'inscription");
      setLoading(false);
    }
  };

  const authenticate = async (username, password) => {
    try {
      setLoad(true);
      const response = await axios.post('http://localhost:8090/api/authenticate', { username, password });
      message.success('Connexion réussie');
      setLoad(false);
      localStorage.setItem('token', response.data.token);
      props.onLoginSuccess();
    } catch (error) {
      message.error("Erreur lors de la connexion");
      setLoad(false);
    }
  };

  return (
    <div className="site-layout-content" style={homePageStyle}>
      <Row justify="center" align="middle" style={{ minHeight: '80vh' }}>
        <Col span={20} style={{ textAlign: 'center' }}>
          <div style={contentWrapperStyle}>
            <Title>TchateMe</Title>
            <Paragraph>
              Bienvenue sur TchateMe, l'application de messagerie qui vous permet de rester connecté avec vos amis et votre famille. Inscrivez-vous dès maintenant et commencez à discuter !
            </Paragraph>
            <Space>
              <Button type="primary" icon={<MessageOutlined />} onClick={handleStartChatting}>
                Commencer à discuter
              </Button>
             
            </Space>
          </div>
        </Col>
      </Row>
      
</div>
);
}

export default HomePage;
