package com.quest.etna.quest_web_java;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.quest.etna.config.JwtTokenUtil;
import com.quest.etna.model.Address;
import com.quest.etna.model.User;
import com.quest.etna.repositories.UserRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@AutoConfigureMockMvc
public class AddressTest {

    @Autowired
    private MockMvc mockMvc;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private ObjectMapper objectMapper;

    @AfterEach
    public void cleanUp() {
        userRepository.deleteAll();
    }

    @Test
    public void testAddress() throws Exception {
        
        mockMvc.perform(get("/api/address"))
                .andExpect(status().isUnauthorized());

                mockMvc.perform(post("/api/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"user2\", \"password\":\"testpassword\"}"))
                .andExpect(status().isCreated());
        
        String response = mockMvc.perform(post("/api/authenticate")
                                 .contentType(MediaType.APPLICATION_JSON)
                                 .content("{\"username\":\"user2\", \"password\":\"testpassword\"}"))
                                 .andExpect(status().isOk())
                                 .andReturn().getResponse().getContentAsString();

        Map<String, Object> jsonResponse = objectMapper.readValue(response, new TypeReference<Map<String, Object>>() {});
        String user1Token = (String) jsonResponse.get("token");
                
        
        // String user1Token = userResponse.substring(10, userResponse.length() - 2);

        mockMvc.perform(get("/api/address")
                .header("Authorization", "Bearer " + user1Token))
                .andExpect(status().isOk());

        Address newAddress = new Address("rue de la paix", "75001", "Paris", "France", null);
        ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
        String jsonAddress = objectMapper.writeValueAsString(newAddress);

        mockMvc.perform(post("/api/address")
                .header("Authorization", "Bearer " + user1Token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonAddress))
                .andExpect(status().isCreated());

        User adminUser = new User();
        adminUser.setUsername("administrateur");
        adminUser.setPassword(passwordEncoder.encode("adminpassword"));
        adminUser.setRole(User.UserRole.ROLE_ADMIN);
        userRepository.save(adminUser);

  /*    String adminResponse = mockMvc.perform(post("/api/authenticate")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"administrateur\", \"password\":\"adminpassword\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
                
        Map<String, Object> Response = objectMapper.readValue(adminResponse, new TypeReference<Map<String, Object>>() {});
        String adminToken = (String) Response.get("token");

        mockMvc.perform(delete("/api/address/1")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk()); */  
    }
    
}
