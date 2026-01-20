package com.quest.etna.config;

import com.quest.etna.model.Conversation;
import com.quest.etna.model.User;
import com.quest.etna.repositories.ConversationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.quest.etna.exception.ConversationExistsException;


import java.util.List;
import java.util.Optional;

@Service
public class ConversationService {

    @Autowired
    private ConversationRepository conversationRepository;


   
    public List<Conversation> getAllConversations(User currentUser) {
        return conversationRepository.findByUser1OrUser2(currentUser, currentUser);
    }
    

    public Conversation getConversationById(Integer id) {
        Optional<Conversation> conversation = conversationRepository.findById(id);
        return conversation.orElse(null);
    }

    public Conversation createConversation(Conversation conversation) {
        User user1 = conversation.getUser1();
        User user2 = conversation.getUser2();

        if (conversationRepository.existsByUser1AndUser2(user1, user2)) {
            throw new ConversationExistsException("Une conversation existe déjà entre ces utilisateurs.");
        }

        return conversationRepository.save(conversation);
    }

    
    public Conversation updateConversation(Integer id, Conversation conversation) {
        Optional<Conversation> existingConversation = conversationRepository.findById(id);
        if (existingConversation.isPresent()) {
            Conversation updatedConversation = existingConversation.get();
            return conversationRepository.save(updatedConversation);
        } else {
            return null;
        }
    }

    public boolean deleteConversation(Integer id) {
        Optional<Conversation> existingConversation = conversationRepository.findById(id);
        if (existingConversation.isPresent()) {
            conversationRepository.deleteById(id);
            return true;
        } else {
            return false;
        }
    }
}
