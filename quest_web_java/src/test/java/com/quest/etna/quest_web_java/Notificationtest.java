package com.quest.etna.quest_web_java;


import com.quest.etna.model.Conversation;
import com.quest.etna.model.Message;
import com.quest.etna.model.User;
import com.quest.etna.config.MessageService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import com.quest.etna.repositories.ConversationRepository;
import com.quest.etna.repositories.UserRepository;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.hamcrest.Matchers.is;


@SpringBootTest
@AutoConfigureMockMvc
public class Notificationtest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    private String token;
    
    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private MessageService messageService ;

    @AfterEach
    public void cleanUp() {
        userRepository.deleteAll();
    }

 
    @Test
    public void testNotifications() throws Exception {

        User user = new User();
        user.setUsername("user1");
        user.setPassword(passwordEncoder.encode("userpassword"));
        user.setRole(User.UserRole.ROLE_USER);
        userRepository.save(user);

        String userResponse = mockMvc.perform(post("/api/authenticate")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content("{\"username\":\"user1\", \"password\":\"userpassword\"}"))
                                    .andExpect(status().isOk())
                                    .andReturn().getResponse().getContentAsString();

        String userToken = userResponse.substring(10, userResponse.length() - 2);

        // Create a conversation
        User user2 = new User();
        user2.setUsername("user2");
        user2.setPassword(passwordEncoder.encode("userpassword"));
        user2.setRole(User.UserRole.ROLE_USER);
        userRepository.save(user2);

        Conversation conversation = new Conversation(user, user2);
        conversationRepository.save(conversation);

        // Create a message
        Message message = new Message(user, conversation, "Hello");
        
        messageService.createMessage(message);

        // Send a notification
        mockMvc.perform(post("/api/notifications")
                .header("Authorization", "Bearer " + userToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"message\":\"New message received\"}"))
                .andExpect(status().isOk());

        // Check if the notification is present
        mockMvc.perform(get("/api/notifications")
                .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].message", is("New message received")));
    } 

 
}
