import React, { useState, useEffect, useRef } from 'react';
import { Layout, List, Typography, Divider, Input, Button, Avatar } from 'antd';
import { SendOutlined, DeleteOutlined } from '@ant-design/icons';
import axios from 'axios';
import SockJS from 'sockjs-client';
import './style.css';

const { Sider, Content } = Layout;
const { Title, Text } = Typography;

function MessagingPage() {
  const [selectedConversation, setSelectedConversation] = useState(null);
  const [conversations, setConversations] = useState([]);
  const [messages, setMessages] = useState([]);
  const [newMessage, setNewMessage] = useState('');
  const [selectedUser, setSelectedUser] = useState(null);
  const [deleteButtonVisible, setDeleteButtonVisible] = useState(true);
  const socketRef = useRef();

  const userAvatars = JSON.parse(localStorage.getItem('userImages')) || {};

  useEffect(() => {
    socketRef.current = new SockJS('http://localhost:8090/websocket-app');

    socketRef.current.onmessage = (event) => {
      const message = JSON.parse(event.data);
      if (message.conversation.id === selectedConversation) {
        setMessages((prevMessages) => [...prevMessages, message]);
      }
    };

    socketRef.current.onclose = () => {
      console.log('connection closed');
    };

    return () => {
      if (socketRef.current && socketRef.current.connected) {
        socketRef.current.close();
      }
    };
  }, [selectedConversation]);

  useEffect(() => {
    fetchAndSetMessages();
  }, [selectedConversation]);

  useEffect(() => {
    async function fetchAndSetConversations() {
      try {
        const response = await axios.get('/api/conversations');
        const fetchedConversations = response.data;
    
        const updatedConversations = fetchedConversations.map((conversation) => {
          const userId = conversation.user2?.id;
          const otherUser = (conversation.user && conversation.user.id === localStorage.getItem('userId')) ? conversation.user2 : conversation.user;
          const userAvatar = userAvatars[userId] || 'default-avatar.jpg';
    
          return {
            ...conversation,
            user: otherUser && otherUser.username,
            avatar: userAvatar,
          };
        });
    
        setConversations(updatedConversations);
      } catch (error) {
        console.error('Erreur lors de la récupération des conversations :', error);
        setConversations([]);
      }
    }    
    
    fetchAndSetConversations();
  }, []);
  

  async function fetchAndSetMessages() {
    try {
      if (selectedConversation !== null) {
        const response = await axios.get(`/api/messages/conversation/${selectedConversation}`);
        const validMessages = response.data.filter((message) => message && message.conversation);

        if (validMessages.length > 0) {
          const participants = validMessages[0].conversation.participants;
          if (participants && participants.length >= 2) {
            console.log('Utilisateur 2:', participants[1].username);
          } else {
            console.warn("Aucun participant trouvé pour l'un des messages");
          }
        } else {
          console.warn("Aucune conversation trouvée pour l'un des messages");
        }

        const updatedMessages = validMessages.map((message) => {
          const userId = message.sender.id;
          const userAvatar = userAvatars[userId] || 'default-avatar.jpg';
          return {
            ...message,
            avatar: userAvatar,
          };
        });

        setMessages(updatedMessages);
      }
    } catch (error) {
      console.error("Erreur lors de la récupération des messages :", error);
      setMessages([]);
    }
  }

  function handleInputChange(event) {
    setNewMessage(event.target.value);
  }

  async function handleDeleteConversation(conversationId) {
    try {
      await axios.delete(`/api/conversations/${conversationId}`);
      // Actualisez la liste des conversations après la suppression
      const updatedConversations = conversations.filter(
        (conversation) => conversation.id !== conversationId
      );
      setConversations(updatedConversations);
    } catch (error) {
      console.error('Erreur lors de la suppression de la conversation :', error);
    }
  }

  async function sendMessage() {
    if (newMessage === '') return;

    const senderId = localStorage.getItem('userId');

    try {
      const response = await axios.post('/api/messages', {
        content: newMessage,
        conversation: {
          id: selectedConversation,
        },
        sender: {
          id: senderId,
        },
      });

      if (response.status === 201) {
        setNewMessage('');
        const msg = JSON.stringify(response.data);
        if (socketRef.current && socketRef.current.send) {
          socketRef.current.send(msg);
        }
      }
    } catch (error) {
      console.error("Erreur lors de l'envoi du message :", error);
    }
  }

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Sider theme="light" width={300} style={{ padding: '20px' }}>
        <Title level={3}>Conversations</Title>
        <Divider />
        <List
          dataSource={conversations}
          renderItem={(item) => (
            <List.Item
            onClick={() => setSelectedConversation(item.id)}
            style={{ cursor: 'pointer', padding: '10px', borderRadius: '5px' }}
            className={item.id === selectedConversation ? 'selected-conversation' : ''}
          >
            <List.Item.Meta
              avatar={<Avatar src={`http://localhost:8010/${item.user2Avatar}`} />}
              title={<Text strong>{item.user2.username}</Text>}
              description={<Text>{item.user1.username}</Text>}
            />
            <DeleteOutlined className="delete-icon" onClick={() => handleDeleteConversation(item.id)} />
          </List.Item>
          
          
          )}
          style={{ overflowY: 'auto', maxHeight: '80vh' }}
        />
      </Sider>
      <Content style={{ padding: '20px' }}>
        {selectedConversation ? (
          <>
            <List
              dataSource={messages}
              renderItem={(item) => (
                <List.Item>
                  <List.Item.Meta
                    avatar={item.isFromUser ? null : <Avatar src={`http://localhost:8010/${item.avatar}`} />}
                    title={<Text strong={item.isFromUser}>{item.sender ? item.sender.username : ''}</Text>}
                    description={<Text>{item.content}</Text>}
                  />
                </List.Item>
              )}
              style={{ overflowY: 'auto', maxHeight: '70vh', marginBottom: '20px' }}
            />
            <Divider />
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <Input
                placeholder="Tapez votre message"
                style={{ flex: 1 }}
                onChange={handleInputChange}
                value={newMessage}
              />
              <Button type="primary" icon={<SendOutlined />} style={{ marginLeft: '10px' }} onClick={sendMessage}>
                Envoyer
              </Button>
            </div>
          </>
        ) : (
          <Title level={3}>Veuillez sélectionner une conversation</Title>
        )}
      </Content>
    </Layout>
  );
}

export default MessagingPage;

