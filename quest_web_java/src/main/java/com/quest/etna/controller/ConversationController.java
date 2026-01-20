package com.quest.etna.controller;

import com.quest.etna.model.Conversation;
import com.quest.etna.model.User;
import com.quest.etna.config.ConversationService;
import com.quest.etna.config.JwtUserDetailsService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.util.List;

@RestController
@RequestMapping("/api/conversations")
public class ConversationController {

    @Autowired
    private ConversationService conversationService;

    @Autowired
    private JwtUserDetailsService jwtUserDetailsService;

    @GetMapping
    @Secured("IS_AUTHENTICATED")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    public ResponseEntity<List<Conversation>> getAllConversations(Authentication authentication) {
        User currentUser = jwtUserDetailsService.getCurrentUser(authentication);
        List<Conversation> conversations = conversationService.getAllConversations(currentUser);
        return ResponseEntity.ok(conversations);

    }

    @GetMapping("/{id}")
    public ResponseEntity<Conversation> getConversationById(@PathVariable Integer id) {
        Conversation conversation = conversationService.getConversationById(id);
        if (conversation != null) {
            return ResponseEntity.ok(conversation);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<Conversation> createConversation(@RequestBody Conversation conversation) {
        Conversation createdConversation = conversationService.createConversation(conversation);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdConversation);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Conversation> updateConversation(@PathVariable Integer id, @RequestBody Conversation conversation) {
        Conversation updatedConversation = conversationService.updateConversation(id, conversation);
        if (updatedConversation != null) {
            return ResponseEntity.ok(updatedConversation);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteConversation(@PathVariable Integer id) {
        boolean deleted = conversationService.deleteConversation(id);
        if (deleted) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
