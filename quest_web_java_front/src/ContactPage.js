import React from 'react';
import { Card, Form, Input, Button, Space } from 'antd';
import { UserOutlined, MailOutlined, MessageOutlined, SendOutlined, PhoneOutlined, EnvironmentOutlined } from '@ant-design/icons';

import backgroundImage from './images/background.png';

const { TextArea } = Input;

const ContactPage = () => {

  const onFinish = (values) => {
    console.log('Form values: ', values);
  };

  const ContactPageStyle = {
    backgroundImage: `url(${backgroundImage})`,
    backgroundSize: 'cover',
    backgroundPosition: 'center',
  };



  return (
    <div style={{ maxWidth: 800, margin: '0 auto', paddingTop: 50, style:{ ContactPageStyle}}}>
      <Card title="Contactez-nous" style={{ width: '100%' }}>
        <Form layout="vertical" onFinish={onFinish}>
          <Form.Item label="Nom" name="name" rules={[{ required: true, message: 'Veuillez entrer votre nom!' }]}>
            <Input prefix={<UserOutlined />} placeholder="Nom" />
          </Form.Item>
          <Form.Item label="Email" name="email" rules={[{ type: 'email', message: 'L\'email n\'est pas valide!' }, { required: true, message: 'Veuillez entrer votre email!' }]}>
            <Input prefix={<MailOutlined />} placeholder="Email" />
          </Form.Item>
          <Form.Item label="Message" name="message" rules={[{ required: true, message: 'Veuillez entrer votre message!' }]}>
            <TextArea prefix={<MessageOutlined />} placeholder="Message" rows={4} />
          </Form.Item>
          <Form.Item>
            <Button type="primary" htmlType="submit" icon={<SendOutlined />}>
              Envoyer
            </Button>
          </Form.Item>
        </Form>
        <div>
          <Space direction="vertical">
            <div>
              <PhoneOutlined /> +33 (780) 63-7717
            </div>
            <div>
              <MailOutlined /> support@tchateme.com
            </div>
            <div>
              <EnvironmentOutlined /> 17 Boulevard John Kennedy, Créteil, France
            </div>
          </Space>
        </div>
      </Card>
    </div>
  );
};

export default ContactPage;
