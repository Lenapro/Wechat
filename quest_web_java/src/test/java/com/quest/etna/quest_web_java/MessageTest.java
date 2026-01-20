package com.quest.etna.quest_web_java;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.quest.etna.model.Conversation;
import com.quest.etna.model.Message;
import com.quest.etna.model.User;
import com.quest.etna.config.MessageService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.quest.etna.repositories.ConversationRepository;
import com.quest.etna.repositories.UserRepository;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Map;

@SpringBootTest
@AutoConfigureMockMvc
public class MessageTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MessageService messageService ;

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private ObjectMapper objectMapper;
    
    private String token;

    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @AfterEach
    public void cleanUp() {
        userRepository.deleteAll();
    }

    @Test
    public void testMessage() throws Exception {
    
        User sender = new User();
        sender.setUsername("sender");
        sender.setPassword(passwordEncoder.encode("senderpassword"));
        sender.setRole(User.UserRole.ROLE_USER);
        userRepository.save(sender);

        User recipient = new User();
        recipient.setUsername("recipient");
        recipient.setPassword(passwordEncoder.encode("recipientpassword"));
        recipient.setRole(User.UserRole.ROLE_USER);
        userRepository.save(recipient);

        String senderResponse = mockMvc.perform(post("/api/authenticate")
                                      .contentType(MediaType.APPLICATION_JSON)
                                      .content("{\"username\":\"sender\", \"password\":\"senderpassword\"}"))
                                      .andExpect(status().isOk())
                                      .andReturn().getResponse().getContentAsString();
        
        Map<String, Object> Response = objectMapper.readValue(senderResponse, new TypeReference<Map<String, Object>>() {});
        String senderToken = (String) Response.get("token");

        Conversation conversation = new Conversation(sender, recipient);
        conversationRepository.save(conversation);

        Message message = new Message(sender, conversation, "Bonjour");
        ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
        String jsonMessage = objectMapper.writeValueAsString(message);

        mockMvc.perform(post("/api/messages")
                .header("Authorization", "Bearer " + senderToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMessage))
                .andExpect(status().isCreated());

        List<Message> messages = messageService.getAllMessages();
        int messageId = messages.get(messages.size() - 1).getId();

        mockMvc.perform(get("/api/messages/" + messageId)
                .header("Authorization", "Bearer " + senderToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(messageId)))
                .andExpect(jsonPath("$.sender.username", is("sender")))
                .andExpect(jsonPath("$.conversation.user1.username", is("sender")))
                .andExpect(jsonPath("$.conversation.user2.username", is("recipient")))
                .andExpect(jsonPath("$.content", is("Bonjour")));
    }
    

}
