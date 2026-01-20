import React, { useState } from 'react';
import { Button, Form, Input, message } from 'antd';
import axios from 'axios';

const UserDetails = ({ user, onUserUpdate = () => {} }) => {
  const [editing, setEditing] = useState(false);

  const onFinish = async (values) => {
    try {
      const response = await axios.put(`/api/user/${user.id}`, values);
      message.success('Profil mis à jour avec succès');
      setEditing(false);
      onUserUpdate(response.data);
    } catch (error) {
      console.error(error); 
      message.error('Erreur lors de la mise à jour du profil');
    }
  };

  const deleteUser = async () => {
    try {
      await axios.delete(`/api/user/${user.id}`);
      message.success('Profil supprimé avec succès');
    } catch (error) {
      message.error('Erreur lors de la suppression du profil');
    }
  };

  if (!user) {
    return <div></div>;
  }

  const canEdit = true;

  if (editing && canEdit) {
    return (
      <Form onFinish={onFinish} layout="vertical" initialValues={user}>
        <Form.Item label="Nom d'utilisateur" name="username">
          <Input />
        </Form.Item>
        <Form.Item label="Mot de passe" name="password">
          <Input.Password />
        </Form.Item>
        <Form.Item>
          <Button type="primary" htmlType="submit">
            Enregistrer
          </Button>
          <Button type="default" onClick={() => setEditing(false)}>
            Annuler
          </Button>
        </Form.Item>
      </Form>
    );
  }

  return (
    <div>
      <h2>Informations de l'utilisateur</h2>
      <p>ID: {user.id}</p>
      <p>Nom d'utilisateur: {user.username}</p>
      <p>Rôle: {user.role}</p>
    
      {canEdit && (
        <>
          <Button type="primary" onClick={() => setEditing(true)}>
            Modifier
          </Button>
          <Button type="danger" onClick={deleteUser}>
            Supprimer
          </Button>
        </>
      )}
    </div>
  );
};

export default UserDetails;
