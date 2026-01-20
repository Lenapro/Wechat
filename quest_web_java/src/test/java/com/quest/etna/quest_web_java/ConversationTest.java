package com.quest.etna.quest_web_java;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.quest.etna.model.Conversation;
import com.quest.etna.model.User;
import com.quest.etna.config.MessageService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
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
public class ConversationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;
    @AfterEach
    public void cleanUp() {
        userRepository.deleteAll();
    }

   @Test
   @Transactional
   public void testConversation() throws Exception {
   
        User user1 = new User();
        user1.setUsername("user1");
        user1.setPassword(passwordEncoder.encode("password1"));
        user1.setRole(User.UserRole.ROLE_USER);
        userRepository.save(user1);

        User user2 = new User();
        user2.setUsername("user2");
        user2.setPassword(passwordEncoder.encode("password2"));
        user2.setRole(User.UserRole.ROLE_USER);
        userRepository.save(user2);

        String user1Response = mockMvc.perform(post("/api/authenticate")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"user1\", \"password\":\"password1\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        Map<String, Object> Response = objectMapper.readValue(user1Response, new TypeReference<Map<String, Object>>() {});
        String user1Token = (String) Response.get("token");
        
        //String user1Token = user1Response.substring(10, user1Response.length() - 2);

        Conversation conversation = new Conversation(user1, user2);
        ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
        String jsonConversation = objectMapper.writeValueAsString(conversation);
        
        String createResult = mockMvc.perform(post("/api/conversations")
                                     .header("Authorization", "Bearer " + user1Token)
                                     .contentType(MediaType.APPLICATION_JSON)
                                     .content(jsonConversation))
                                     .andExpect(status().isCreated())
                                     .andReturn().getResponse().getContentAsString();

        Map<String, Object> createResponseMap = objectMapper.readValue(createResult, new TypeReference<Map<String, Object>>() {});
        Integer conversationId = (Integer) createResponseMap.get("id");

        mockMvc.perform(get("/api/conversations/" + conversationId) 
                .header("Authorization", "Bearer " + user1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(conversationId)))
                .andExpect(jsonPath("$.user1.id", is(user1.getId())))
                .andExpect(jsonPath("$.user2.id", is(user2.getId())));

        mockMvc.perform(delete("/api/conversations/" + conversationId)
                .header("Authorization", "Bearer " + user1Token))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/conversations/" + conversationId)
                .header("Authorization", "Bearer " + user1Token))
                .andExpect(status().isNotFound());
}

}