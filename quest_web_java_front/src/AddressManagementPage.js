import React, { useState, useEffect } from 'react';
import { Layout, List, Button, Card, message, Modal, Form, Input, Space, Dropdown, Menu } from 'antd';
import { EllipsisOutlined } from '@ant-design/icons';



import axios from 'axios';

const AddressManagementPage = () => {
  const [addresses, setAddresses] = useState([]);
  const [isModalVisible, setIsModalVisible] = useState(false);
  const [isEditModalVisible, setIsEditModalVisible] = useState(false);
  const [formData, setFormData] = useState({});


  const fetchAddresses = async () => {
    try {
      const token = localStorage.getItem('token');
      const response = await axios.get('/api/address', {
        headers: {
          'Authorization': `Bearer ${token}`,
        },
      });

      if (response.status === 200) {
        setAddresses(response.data);
      }
    } catch (error) {
      message.error('Erreur lors de la récupération des adresses.');
    }
  };

  const showModal = () => {
    setIsModalVisible(true);
  };

  const showEditModal = (address) => {
    setFormData(address);
    setIsEditModalVisible(true);
  };
  
  const deleteAddress = async (id) => {
    try {
      const token = localStorage.getItem('token');
      const response = await axios.delete(`/api/address/${id}`, {
        headers: {
          'Authorization': `Bearer ${token}`,
        },
      });

      if (response.status === 200) {
        message.success('Adresse supprimée avec succès');
        fetchAddresses();
      }
    } catch (error) {
      message.error('Erreur lors de la suppression de l\'adresse');
    }
  };
  

  const menu = (address) => (
    <Menu>
      <Menu.Item key="1" onClick={() => showEditModal(address)}>
        Modifier
      </Menu.Item>
      <Menu.Item key="2" onClick={() => deleteAddress(address.id)}>
        Supprimer
      </Menu.Item>
    </Menu>
  );


  const handleFormSubmit = async (values) => {
    try {
      const token = localStorage.getItem('token');
      const response = await axios.post('/api/address', values, {
        headers: {
          'Authorization': `Bearer ${token}`,
        },
      });
  
      if (response.status === 200 || response.status === 201) {
        message.success('Adresse ajoutée avec succès');
        setIsModalVisible(false);
        fetchAddresses();
      }
    } catch (error) {
      message.error('Erreur lors de l\'ajout de l\'adresse');
    }
  };
  
  useEffect(() => {
    fetchAddresses();
  }, []);

  const handleEditFormSubmit = async (values) => {
    try {
      const token = localStorage.getItem('token');
      const response = await axios.put(`/api/address/${formData.id}`, values, {
        headers: {
          'Authorization': `Bearer ${token}`,
        },
      });
  
      if (response.status === 200) {
        message.success('Adresse modifiée avec succès');
        setIsEditModalVisible(false);
        fetchAddresses();
      }
    } catch (error) {
      message.error('Erreur lors de la modification de l\'adresse');
    }
  };
  return (
    <Layout>
      <Layout.Content style={{ padding: '50px' }}>
        <Card title="Gestion des adresses">
          <List
            itemLayout="horizontal"
            dataSource={addresses}
            renderItem={address => (
              <List.Item>
                <List.Item.Meta
                  title={address.street}
                  description={`${address.postalCode}, ${address.city}, ${address.country}`}
                />
                <List.Item
                actions={[
                  <Dropdown
                    overlay={() => menu(address)}
                    trigger={['click']}
                  >
                    <span style={{ cursor: 'pointer' }}>
                      Actions <EllipsisOutlined />
                    </span>
                  </Dropdown>,
                ]}
                
              ></List.Item>
              </List.Item>
            )}
          />
          <Button type="primary" style={{ marginTop: '20px' }} onClick={showModal}>
            Ajouter une nouvelle adresse
          </Button>
        </Card>
        <Modal
  title="Ajouter une nouvelle adresse"
  visible={isModalVisible}
  onCancel={() => setIsModalVisible(false)}
  footer={null}
>
<Form layout="vertical" onFinish={handleFormSubmit}>
    <Form.Item label="Rue" name="street">
      <Input placeholder="Entrez la rue" />
    </Form.Item>
    <Form.Item label="Code postal" name="postalCode">
      <Input placeholder="Entrez le code postal" />
    </Form.Item>
    <Form.Item label="Ville" name="city">
      <Input placeholder="Entrez la ville" />
    </Form.Item>
    <Form.Item label="Pays" name="country">
      <Input placeholder="Entrez le pays" />
    </Form.Item>
    <Space>
      <Button type="primary" htmlType="submit">
        Enregistrer
      </Button>
      <Button onClick={() => setIsModalVisible(false)}>
        Annuler
      </Button>
    </Space>
  </Form>
</Modal>

 <Modal
          title="Modifier l'adresse"
          visible={isEditModalVisible}
          onCancel={() => setIsEditModalVisible(false)}
          footer={null}
        >
          <Form layout="vertical" onFinish={handleEditFormSubmit} initialValues={formData}>
            <Form.Item
              label="Rue"
              name="street"
              rules={[{ required: true, message: 'Veuillez saisir une rue' }]}
            >
              <Input />
            </Form.Item>
            <Form.Item
              label="Code Postal"
              name="postalCode"
              rules={[{ required: true, message: 'Veuillez saisir un code postal' }]}
            >
              <Input />
            </Form.Item>
            <Form.Item
              label="Ville"
              name="city"
              rules={[{ required: true, message: 'Veuillez saisir une ville' }]}
            >
              <Input />
            </Form.Item>
            <Form.Item
              label="Pays"
              name="country"
              rules={[{ required: true, message: 'Veuillez saisir un pays' }]}
            >
              <Input />
            </Form.Item>
            <Form.Item>
              <Space>
                <Button type="primary" htmlType="submit">
                 Modifier
                </Button>
                <Button onClick={() => setIsEditModalVisible(false)}>
                  Annuler
                </Button>
              </Space>
            </Form.Item>
          </Form>
        </Modal>

      </Layout.Content>
    </Layout>
  );
};

export default AddressManagementPage;
