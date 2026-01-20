import { Table, Space, Button, Modal, Form, Input, message } from 'antd';
import axios from 'axios';
// import UserDetails from './UserDetails';

import React, { useState, useEffect } from 'react';

const UserAddressPage = () => {
    const [modalVisible, setModalVisible] = useState(false);
    const [addModalVisible, setAddModalVisible] = useState(false);
    const [addresses, setAddresses] = useState(null);
    const [currentAddress, setCurrentAddress] = useState(null);
    const [form] = Form.useForm();

    const handleEditClick = (address) => {
        setCurrentAddress(address);
        form.setFieldsValue(address);
        setModalVisible(true);
      };
    
    const handleDeleteClick = async (addressId) => {
        try {
          await axios.delete(`/api/address/${addressId}`);
          setModalVisible(false);
          message.success('adresse supprimée avec success');
          fetchAddresses();
        } catch (error) {
          console.error('Error deleting address:', error);
        }
      };
    
      const handleModalOk = async () => {
        try {
          const values = await form.validateFields();
          await axios.put(`/api/address/${currentAddress.id}`, values);
          setModalVisible(false);
          message.success('adresse modifiée avec success')
          fetchAddresses();
        } catch (error) {
          console.error('Error updating address:', error);
        }
      };
    
      const handleModalCancel = () => {
        setCurrentAddress(null);
        form.resetFields();
        setModalVisible(false);
      };

      const handleAddClick = () => {
        setAddModalVisible(true);
        form.resetFields(); 
      };
      

    useEffect(() => {
        fetchAddresses();
    }, []);

    const handleAddOk = async () => {
      try {
        const values = await form.validateFields();
        await axios.post('/api/address/', values);
        setAddModalVisible(false);
        message.success('Adresse ajoutée avec succès');
        fetchAddresses();
      } catch (error) {
        console.error('Error adding address:', error);
      }
    };
    const fetchAddresses = async () => {
        try {
        const response = await axios.get(`/api/address/`);
        setAddresses(response.data);
        } catch (error) {
        console.error('Error fetching addresses:', error);
        }
    };

  /*const createAddress = async (address) => {
    try {
      await axios.post('/api/address/', address);
      
      fetchUsers();
    } catch (error) {
      console.error('Error creating address:', error);
    }
  };

  const handleShowAddressesClick = (user) => {
    if (showAddresses && selectedUser && selectedUser.id === user.id) {
      setShowAddresses(false);
      setSelectedUser(null);
    } else {
      setSelectedUser(user);
      fetchAddresses(user.id);
      setShowAddresses(true);
    }
  };*/

const columns = [
    {
      title: 'ID',
      dataIndex: 'id',
      key: 'id',
    },
    {
      title: 'Rue',
      dataIndex: 'street',
      key: 'street',
    },
    {
      title: 'Code postal',
      dataIndex: 'postalCode',
      key: 'postalCode',
    },
    {
      title: 'Ville',
      dataIndex: 'city',
      key: 'city',
    },
    {
      title: 'Pays',
      dataIndex: 'country',
      key: 'country',
    },
    {
      title: 'Action',
      key: 'action',
      render: (_, address) => (
        <Space size="middle">
          <Button type="primary" onClick={() => {
            console.log("Selected adresse:", address)
            handleEditClick(address)}}>Modifier</Button>
          <Button type="danger" onClick={() => handleDeleteClick(address.id)}>Supprimer</Button>
        </Space>
      ),
    },
  ];


  return (
    <div>
      <h1>Liste de toutes les addresses</h1>
    
      <div>
        <Table dataSource={addresses} columns={columns} rowKey="id" />
        <Modal
            title="Modifier l'adresse"
            visible={modalVisible}
            onOk={handleModalOk}
            onCancel={handleModalCancel}
        >
            <Form form={form}>
            <Form.Item
                name="street"
                label="Rue"
                rules={[{ required: true, message: 'La rue est requise' }]}
            >
                <Input />
            </Form.Item>
            <Form.Item
                name="postalCode"
                label="Code postal"
                rules={[{ required: true, message: 'Le code postal est requis' }]}
            >
                <Input />
            </Form.Item>
            <Form.Item
                name="city"
                label="Ville"
                rules={[{ required: true, message: 'La ville est requise' }]}
            >
                <Input />
            </Form.Item>
            <Form.Item
                name="country"
                label="Pays"
                rules={[{ required: true, message: 'Le pays est requis' }]}
            >
                <Input />
            </Form.Item>
            </Form>
        </Modal>
      </div>
      <Button style={{ backgroundColor: 'green', color: 'white'}} onClick={handleAddClick}>Ajouter une nouvelle adresse</Button>
      <Modal
            title="Ajouter une adresse"
            visible={addModalVisible}
            onOk={handleAddOk}
            onCancel={() => setAddModalVisible(false)}
        >
            <Form form={form}>
            <Form.Item
                name="street"
                label="Rue"
                rules={[{ required: true, message: 'La rue est requise' }]}
            >
                <Input />
            </Form.Item>
            <Form.Item
                name="postalCode"
                label="Code postal"
                rules={[{ required: true, message: 'Le code postal est requis' }]}
            >
                <Input />
            </Form.Item>
            <Form.Item
                name="city"
                label="Ville"
                rules={[{ required: true, message: 'La ville est requise' }]}
            >
                <Input />
            </Form.Item>
            <Form.Item
                name="country"
                label="Pays"
                rules={[{ required: true, message: 'Le pays est requis' }]}
            >
                <Input />
            </Form.Item>
            </Form>
        </Modal>
    </div>
  );
};

export default UserAddressPage;
