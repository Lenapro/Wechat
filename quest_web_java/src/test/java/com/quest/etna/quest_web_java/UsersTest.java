package com.quest.etna.quest_web_java;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quest.etna.model.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.quest.etna.repositories.UserRepository;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.springframework.security.crypto.password.PasswordEncoder;


@SpringBootTest
@AutoConfigureMockMvc
public class UsersTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    private String token;

    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private ObjectMapper objectMapper;

    @AfterEach
    public void cleanUp() {
        userRepository.deleteAll();
    }
   
    @Test
    public void testUser() throws Exception {

        User user = new User();
        user.setUsername("user");
        user.setPassword(passwordEncoder.encode("userpassword"));
        user.setRole(User.UserRole.ROLE_USER);
        userRepository.save(user);
        
        String userResponse = mockMvc.perform(post("/api/authenticate")
                                     .contentType(MediaType.APPLICATION_JSON)
                                     .content("{\"username\":\"user\", \"password\":\"userpassword\"}"))
                                     .andExpect(status().isOk())
                                     .andReturn().getResponse().getContentAsString();

        //String userToken = userResponse.substring(10, userResponse.length() - 2);
        Map<String, Object> jsonResponse = objectMapper.readValue(userResponse, new TypeReference<Map<String, Object>>() {});
        String userToken = (String) jsonResponse.get("token");
        Integer userId = (Integer) jsonResponse.get("userId");
        
        mockMvc.perform(get("/api/user/"))
                .andExpect(status().isUnauthorized());
        
        mockMvc.perform(get("/api/user/")
                .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/user/" + userId)
                .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk());

// création d'un nouveau user avec le role admin

        User admin = new User();
        admin.setUsername("admin1");
        admin.setPassword(passwordEncoder.encode("adminpassword"));
        admin.setRole(User.UserRole.ROLE_ADMIN);
        userRepository.save(admin);

        
        String adminResponse = mockMvc.perform(post("/api/authenticate")
                                     .contentType(MediaType.APPLICATION_JSON)
                                     .content("{\"username\":\"admin1\", \"password\":\"adminpassword\"}"))
                                     .andExpect(status().isOk())
                                     .andReturn().getResponse().getContentAsString();

        //String adminToken = Response.substring(10, Response.length() - 2);

        Map<String, Object> adminResponseToken = objectMapper.readValue(adminResponse, new TypeReference<Map<String, Object>>() {});
        String adminToken = (String) adminResponseToken.get("token");

        Integer adminId = (Integer) adminResponseToken.get("userId");

        mockMvc.perform(delete("/api/user/" + adminId)
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
        
        }
 
}
