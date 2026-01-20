package com.quest.etna.controller;

import com.quest.etna.model.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import com.quest.etna.config.MessageService;

@Controller
public class WebSocketController {

    @Autowired
    private MessageService messageService;

    @MessageMapping("/message")
    @SendTo("/topic/messages")
    public Message broadcastMessage(Message message) {
        messageService.createMessage(message);
        return message;
    }
}
