package com.quest.etna.repositories;

import com.quest.etna.model.Conversation;
import com.quest.etna.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Integer> {
    List<Message> findByConversation(Conversation conversation);
}
