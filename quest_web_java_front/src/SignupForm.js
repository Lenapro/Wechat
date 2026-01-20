import React, { useState } from 'react';
import { Form, Input, Button, message } from 'antd';
import axios from 'axios';

const SignupForm = () => {
  const [loading, setLoading] = useState(false);

  const onFinish = async (values) => {
    try {
      setLoading(true);
      await axios.post('/api/register', values);
      message.success('Inscription réussie');
      setLoading(false);
      
    } catch (error) {
      message.error("Erreur lors de l'inscription");
      setLoading(false);
    }
  };

  return (
    <Form
      onFinish={onFinish}
      layout="vertical"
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
  
  
        <Form.Item>
          <Button type="primary" htmlType="submit" loading={loading}>
            S'inscrire
          </Button>
        </Form.Item>
      </Form>
    );
  };
  
  export default SignupForm;
