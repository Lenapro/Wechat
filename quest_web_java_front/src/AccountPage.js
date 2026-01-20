import React, { useState, useEffect } from 'react';
import { Layout, Menu, Card, Form, Input, Button, Upload, message } from 'antd';
import { UserOutlined, LockOutlined, MailOutlined, LoadingOutlined, PlusOutlined } from '@ant-design/icons';
import './AccountPage.module.css';
import AddressManagementPage from './AddressManagementPage';
import axios from 'axios';

const AccountPage = ({ onImageUrlChange }) => {
  const [loading, setLoading] = useState(false);
  const [imageUrl, setImageUrl] = useState('');
  const { Sider, Content } = Layout;
  const [showAddressManagement, setShowAddressManagement] = useState(false);
  const [selectedMenuKey, setSelectedMenuKey] = useState('1');

  const userId = localStorage.getItem('userId');
  const token = localStorage.getItem('token');

  const onFinish = async (values) => {
    try {
      const token = localStorage.getItem('token');
      const response = await axios.put(
        '/api/me' ,
        {
          username: values.username,
          password: values.password,
        },
        {
          headers: {
            'Authorization': `Bearer ${token}`,
          },
        },
      );
      if (response.status === 200) {
        message.success('Les informations du compte ont été mises à jour.');
      } else {
        message.error('Erreur lors de la mise à jour des informations du compte.');
      }
    } catch (error) {
      message.error('Erreur lors de la mise à jour des informations du compte.');
    }
  };

  const beforeUpload = (file) => {
    const isJpgOrPng = file.type === 'image/jpeg' || file.type === 'image/png';
    if (!isJpgOrPng) {
      message.error('Vous pouvez seulement télécharger des fichiers JPG/PNG!');
    }
    const isLt2M = file.size / 1024 / 1024 < 2;
    if (!isLt2M) {
      message.error("La taille de l'image doit être inférieure à 2MB!");
    }
    return isJpgOrPng && isLt2M;
  };

  const handleLogout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('userId');
    window.location.href = '/';
  };
  const handleChange = (info) => {
    // console.log(info)
    if (info.file.status === 'done') {
      // Récupérez l'URL de l'image téléchargée depuis la réponse du serveur
      console.log(info.file);
      const uploadedImageUrl = URL.createObjectURL(info.file.originFileObj);
      //setImageUrl(uploadedImageUrl);
      console.log(uploadedImageUrl);
      localStorage.setItem('imageUrl', uploadedImageUrl)
      //onImageUrlChange(uploadedImageUrl);
    }
  };

  const handleAddressManagementClick = () => {
    setShowAddressManagement(true);
  };
  const handleDeleteAccount = async () => {
    try {
      const token = localStorage.getItem('token');
      const userId = localStorage.getItem('userId');
      const response = await axios.delete(`/api/user/${userId}`, {
        headers: {
          'Authorization': `Bearer ${token}`,
        },
      });
      if (response.status === 200) {
        message.success('Le compte a été supprimé avec succès.');
        localStorage.removeItem('token');
        window.location.href = '/';
      } else {
        message.error('Erreur lors de la suppression du compte.');
      }
    } catch (error) {
      message.error('Erreur lors de la suppression du compte.');
    }
  };

  useEffect(() => {
    const fetchProfileImage = async () => {
      try {
        const userId = localStorage.getItem('userId');
        const response = await axios.get(`/api/${userId}/images`);
        const images = response.data;
        if(images && images.length > 0) {
          const lastImage = images[images.length -1];
          setImageUrl(lastImage.name);
          localStorage.setItem('imageUrl', lastImage.name)
          onImageUrlChange(lastImage.name)
        }
        //setImageUrl(response.data.path);
      } catch (error) {
        console.error('Error fetching profile image:', error);
      }
    };

    fetchProfileImage();
  }, []);

  
  const uploadButton = (
    <div>
      {imageUrl ? (
        <img src={`http://localhost:8010/${imageUrl}`} alt="Uploaded" style={{ maxWidth: '100%', maxHeight: '100%' }} />
      ) : (
        <div>
          <PlusOutlined />
          <div className="ant-upload-text">Télécharger</div>
        </div>
      )}
    </div>
  );

  return (
    <Layout className="account-layout">
      <Sider width={250}  className="custom-sider" style={{ backgroundColor: 'white'}}>
        <Menu mode="vertical" defaultSelectedKeys={['1']} className="custom-menu">
          <Menu.Item key="1" className="custom-menu-item" onClick={()=> setSelectedMenuKey('1')}>Gestion du compte</Menu.Item>
         <Menu.Item key="2" className="custom-menu-item" onClick={()=> setSelectedMenuKey('2')}>
              Gestion des adresses
          </Menu.Item>

          <Menu.Item key="3" onClick={(handleLogout)} className="custom-menu-item">
            Se déconnecter
          </Menu.Item>
          <Menu.Item key="4" danger className="custom-menu-item" onClick={handleDeleteAccount}>
            Suppression du compte
          </Menu.Item>
        </Menu>
      </Sider>
      


      <Content className="account-content">
      {selectedMenuKey === '2' ? (
          <AddressManagementPage />
        ) : (
        <div className="account-container">
          <Card title="Mon compte" className="account-card">
            <Form layout="vertical" onFinish={onFinish} className="account-form">
              <Form.Item label="Photo de profil:" name="profilePicture">
                <div className="account-avatar">
                  <Upload
                    name="file"
                    listType="picture-card"
                    className="avatar-uploader"
                    showUploadList={false}
                    action={`/api/${userId}/images`}
                    headers={{ Authorization: `Bearer ${token}` }}
                    beforeUpload={beforeUpload}
                    onChange={handleChange}
                  >
                    {uploadButton}
                  </Upload>
                  <div className="upload-instructions">
                    <p>Cliquez pour télécharger une image de profil</p>
                    <p>Formats supportés: JPEG, PNG</p>
                    <p>Taille maximale: 2 Mo</p>
                  </div>
                </div>
              </Form.Item>
              <Form.Item label="Nom d'utilisateur" name="username" rules={[{ required: true, message:                'Veuillez entrer votre nom d\'utilisateur!' }]}>
                <Input prefix={<UserOutlined />} placeholder="Nom d'utilisateur" />
              </Form.Item>
              <Form.Item label="Mot de passe" name="password" rules={[{ required: true, message: 'Veuillez entrer votre mot de passe!' }]}>
                <Input.Password prefix={<LockOutlined />} placeholder="Mot de passe" />
              </Form.Item>
            
              <Form.Item>
                <Button type="primary" htmlType="submit" className="submit-button">
                  Mettre à jour
                </Button>
              </Form.Item>
            </Form>
            <Button type="primary" danger onClick={(handleLogout)} className="logout-button">
              Se déconnecter
            </Button>
          </Card>
        </div>
         )}
      </Content>
    </Layout>
  );
};

export default AccountPage;

