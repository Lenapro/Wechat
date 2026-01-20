package com.quest.etna.quest_web_java;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.Map;

@SpringBootTest
@AutoConfigureMockMvc
public class AuthenticationTest {

    @Autowired
    private MockMvc mockMvc;

    private String token;

    @Autowired
    private ObjectMapper objectMapper;

    @Transactional
    public void setUp() throws Exception {

        mockMvc.perform(post("/api/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"testuser1\", \"password\":\"testpassword\"}"))
                .andExpect(status().isCreated());

        String response = mockMvc.perform(post("/api/authenticate")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"testuser1\", \"password\":\"testpassword\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        token = response.substring(10, response.length() - 2);
    }

    @Test
    public void testAuthenticate() throws Exception {
        

        mockMvc.perform(post("/api/register")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"username\":\"testuser1\", \"password\":\"testpassword\"}"))
        .andExpect(status().isCreated());

        mockMvc.perform(post("/api/register")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"username\":\"testuser1\", \"password\":\"testpassword\"}"))
        .andExpect(status().isConflict());
                
  
        String response2 = mockMvc.perform(post("/api/authenticate")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"username\":\"testuser1\", \"password\":\"testpassword\"}"))
        .andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString();

        //String token2 = response2.substring(10, response2.length() - 2);
        
        Map<String, Object> jsonResponse = objectMapper.readValue(response2, new TypeReference<Map<String, Object>>() {});
        String token2 = (String) jsonResponse.get("token");
        
        mockMvc.perform(get("/api/me")
        .header("Authorization", "Bearer " + token2))
        .andExpect(status().isOk())
        .andExpect(jsonPath("username").value("testuser1"))
        .andExpect(jsonPath("role").value("ROLE_USER"));

    }
   

 
}
