import axios from 'axios';
import { Table, Button, message, Space, Modal, Form, Input, Avatar } from 'antd';
import UserDetails from './UserDetails';
import { useNavigate } from 'react-router-dom';
import React, { useState, useEffect } from 'react';

const UserListPage = () => {
  const [loading, setLoading] = useState(false);
  const [users, setUsers] = useState([]);
  const [currentUser, setCurrentUser] = useState(null);
  const [selectedUser, setSelectedUser] = useState(null);
  const [Conversation, setConversation] = useState(false);
  const [userRole, setUserRole] = useState(null);
  const [modalVisible, setModalVisible] = useState(false);
  const [addModalVisible, setAddModalVisible] = useState(false);
  const [userImages, setUserImages] = useState({});
  const [userId, setUserId] = useState([]);

  const [form] = Form.useForm();
  const navigate= useNavigate();
  
  useEffect(() => {
    fetchUsers();
    fetchCurrentUser();

    const storedUserImages = localStorage.getItem('userImages');
    if (storedUserImages) {
      const userImageNames = JSON.parse(storedUserImages);
      setUserImages(userImageNames);
    } else {
      fetchUserImages();
    }
  }, []);

  const fetchUsers = async () => {
    try {
      const response = await axios.get('/api/user/');
      setUsers(response.data);
      const userIds = response.data.map((user) => user.id);
      setUserId(userIds);
      console.log(userIds);
    } catch (error) {
      console.error('Error fetching users:', error);
    }
  };
  const fetchCurrentUser = async () => {
    try {
      const response = await axios.get('/api/me');
      console.log("Current user data:", response.data); 
      setCurrentUser(response.data);
      setUserRole(response.data.role);
    } catch (error) {
      console.error('Error fetching current user:', error);
    }
  };
  
  const handleCreateConversationClick = async (selectedUser) => {
    try {
      const userId = localStorage.getItem('userId');
      console.log(userId); 
      const user2Response = await axios.get(`/api/user/${selectedUser}`);
      const user2 = user2Response.data;
      const user2Name = user2.username;
      console.log(user2Name);


      console.log(user2);

      const newConversation = {
        user1: { id: userId },
        user2: { id: user2.id, username: user2Name },
      };
      
      await axios.post('/api/conversations', newConversation);
      message.success('Conversation créée avec succès');
      setConversation(true);
      console.log("Nom de l'utilisateur 2 :", user2Name);

      navigate('/message'); 
    } catch (error) {
      message.error("Erreur");
      setConversation(false);
    }
  };

  const handleEditClick = (userSelected) => {
    setSelectedUser(userSelected);
    form.setFieldsValue(userSelected);
    setModalVisible(true);
  };

  const handleShowRegisterModal = () => {
    setAddModalVisible(true);
    form.resetFields(); 
  };

  
  const handleModalEdit = async () => {
    try {
      const values = await form.validateFields();
      await axios.put(`/api/user/${selectedUser.id}`, values);
      setModalVisible(false);
      message.success('utilisateur modifié avec success')
      fetchUsers();
    } catch (error) {
      console.error('Error updating address:', error);
    }
  };

  const handleDeleteClick = async (userId) => {
    try {
      await axios.delete(`/api/user/${userId}`);
      setModalVisible(false);
      message.success('utilisateur supprimé avec success');
      fetchUsers();
    } catch (error) {
      console.error('Error deleting address:', error);
    }
  };

  const handleModalRegister = async () => {
    try {
      const values = await form.validateFields();
      await axios.post('/api/register', values);
      setAddModalVisible(false);
      message.success('User ajoutée avec succès');
      fetchUsers();
    } catch (error) {
      console.error('Error adding address:', error);
    }
  };

  const fetchUserImages = async () => {
    try {
      const userImageNames = {};

      await Promise.all(
        userId.map(async (id) => {
          const response = await axios.get(`/api/${id}/images`);
          const images = response.data;
          if (images && images.length > 0) {
            images.forEach((image) => {
              const imageName = image.name;
              console.log(imageName)
              // Remplacez "name" par la propriété correcte contenant le nom de l'image
              userImageNames[id] = imageName;
            });
          }
          //const imageUrl = getImageUrl(imagePath); // Utilisez la fonction getImageUrl pour générer l'URL complète de l'image
          //userImageUrls[user.id] = imageUrl;
          //console.log(imageName);
          
        })
      );
      localStorage.setItem('userImages', JSON.stringify(userImageNames));
      setUserImages(userImageNames);
  
    } catch (error) {
      console.error('Error fetching user images:', error);
    }
  };
  
  const columns = [

    {
      title: "Nom d'utilisateur",
      dataIndex: 'username',
      key: 'username',
      
      render: (text, record) => {
        const imageUrl = userImages[record.id];
        console.log(imageUrl);
        return (
          <Space>
            {imageUrl ? (
              <Avatar src={`http://localhost:8010/${imageUrl}`} />
            ) : (
              <Avatar />
            )}
            <span>{record.username}</span>
          </Space>
        );
      }
    },
  
   { title: 'Actions',
    key: 'actions',
    render: (_, record) => (
      <Space size="middle">
        <Button
      
      onClick={() => {
        console.log("Selected user ID:", record.id); 
        currentUser && handleCreateConversationClick(record.id);
      }}
      type="primary"
      disabled={!currentUser}
      >
        Créer une conversation
      </Button>
        <Button style={{ display: userRole === 'ROLE_USER' ? 'none' : 'block', backgroundColor: 'slateBlue', color: 'white'}} onClick={() => {
          handleEditClick(record)} } >Modifier</Button>
        <Button type="danger" style={{ display: userRole === 'ROLE_USER' ? 'none' : 'block'}} onClick={() => handleDeleteClick(record.id)}>Supprimer</Button>
      </Space>
    ),
  },
  ];

  return (
    <div>
      <h1>Liste des utilisateurs</h1>
    
      <Table
        dataSource={users}
        columns={columns}
        rowKey="id"
      />
      <UserDetails user={selectedUser} style={{ display: userRole === 'ROLE_USER' ? 'none' : 'block' }}/>
      <Modal
        title="Modifier les informations de l'utilisateur"
        visible={modalVisible}
        onOk={handleModalEdit}
        onCancel={() => setModalVisible(false)}
      >
        <Form form={form}
        >
        <Form.Item
          label="Nom d'utilisateur"
          name="username"
          rules={[{ required: true, message: "Veuillez saisir votre nom d'utilisateur" }]}
        >
          <Input />
        </Form.Item>

      
        <Form.Item
          label="Mot de passe"
          name="password"
          rules={[{ required:true, message: "Veuillez saisir votre mot de passe" }]}
          >
            <Input.Password />
        </Form.Item>
        </Form>
      </Modal>
      <div>
        <Button style={{ display: userRole === 'ROLE_USER' ? 'none' : 'block', backgroundColor: 'green', color: 'white', marginTop: '16px'}} onClick={handleShowRegisterModal} >Ajouter un nouvel utilisateur</Button>
        <Modal
        title="Modifier les informations de l'utilisateur"
        visible={addModalVisible}
        onOk={handleModalRegister}
        onCancel={() => setAddModalVisible(false)}
      >
        <Form form={form}
        >
        <Form.Item
          label="Nom d'utilisateur"
          name="username"
          rules={[{ required: true, message: "Veuillez saisir votre nom d'utilisateur" }]}
        >
          <Input />
        </Form.Item>

      
        <Form.Item
          label="Mot de passe"
          name="password"
          rules={[{ required:true, message: "Veuillez saisir votre mot de passe" }]}
          >
            <Input.Password />
        </Form.Item>
        </Form>
      </Modal>
      </div>
    </div>
  );
};

export default UserListPage;
