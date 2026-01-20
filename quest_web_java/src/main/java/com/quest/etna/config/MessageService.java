package com.quest.etna.config;

import com.quest.etna.model.Conversation;
import com.quest.etna.model.Message;
import com.quest.etna.repositories.ConversationRepository;
import com.quest.etna.repositories.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.springframework.messaging.simp.SimpMessagingTemplate;


import java.util.List;

@Service
public class MessageService {

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate; 


    public List<Message> getAllMessages() {
        return messageRepository.findAll();
    }

    public Message getMessageById(Integer id) {
        return messageRepository.findById(id).orElse(null);
    }

    public Message createMessage(Message message) {
        Message createdMessage = messageRepository.save(message);
        messagingTemplate.convertAndSend("/topic/newMessage", createdMessage);
        return createdMessage;
    }

    public Message updateMessage(Integer id, Message newMessage) {
        return messageRepository.findById(id)
                .map(message -> {
                    message.setSender(newMessage.getSender());
                    message.setConversation(newMessage.getConversation());
                    message.setContent(newMessage.getContent());
                    return messageRepository.save(message);
                })
                .orElse(null);
    }

    public boolean deleteMessage(Integer id) {
        Message message = messageRepository.findById(id).orElse(null);
        if (message != null) {
            messageRepository.delete(message);
            return true;
        } else {
            return false;
        }
    }

    public List<Message> getMessagesByConversation(Integer conversationId) {
        Conversation conversation = conversationRepository.findById(conversationId).orElse(null);
        if (conversation != null) {
            return messageRepository.findByConversation(conversation);
        } else {
            return null;
        }
    }
}
