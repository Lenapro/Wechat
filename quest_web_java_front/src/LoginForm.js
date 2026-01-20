import React, { useState } from 'react';
import { Form, Input, Button, message } from 'antd';
import axios from 'axios';

const LoginForm = (props) => {
  const [loading, setLoading] = useState(false);

  const onFinish = async (values) => {
    try {
      setLoading(true);
      const response = await axios.post('/api/authenticate', values);
      message.success('Connexion réussie');
      setLoading(false);
      const token = response.data.token;
      const userId = response.data.userId; // Extract the user ID from the response
      localStorage.setItem('token', token);
      localStorage.setItem('userId', userId);
      props.onLoginSuccess();
    } catch (error) {
      message.error("Erreur lors de la connexion");
      setLoading(false);
    }
  };

  return (
    <Form
      onFinish={onFinish}
      layout="vertical"
    >
      <Form.Item
        label="Username"
        name="username"
        rules={[{ required: true, message: "Veuillez saisir votre username" }]}
      >
        <Input />
      </Form.Item>

      <Form.Item
        label="Mot de passe"
        name="password"
        rules={[{ required: true, message: "Veuillez saisir votre mot de passe" }]}
      >
        <Input.Password />
      </Form.Item>

      <Form.Item>
        <Button type="primary" htmlType="submit" loading={loading}>
          Se connecter
        </Button>
      </Form.Item>
    </Form>
  );
};

export default LoginForm;
