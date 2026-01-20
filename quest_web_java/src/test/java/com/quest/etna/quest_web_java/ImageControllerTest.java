package com.quest.etna.quest_web_java;

import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.hamcrest.Matchers.equalTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.quest.etna.model.Image;

import com.quest.etna.repositories.ImageRepository;
import com.quest.etna.repositories.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

@SpringBootTest
@AutoConfigureMockMvc
public class ImageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ImageRepository imageRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private String token;

    private Integer userId;

    @AfterEach
    public void cleanUp() {
        userRepository.deleteAll();
    }

    @BeforeEach
    @Transactional
    public void setUp() throws Exception {
        
        mockMvc.perform(post("/api/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"userTest\", \"password\":\"testpassword\"}"))
                .andExpect(status().isCreated());
        
        String response = mockMvc.perform(post("/api/authenticate")
                                 .contentType(MediaType.APPLICATION_JSON)
                                 .content("{\"username\":\"userTest\", \"password\":\"testpassword\"}"))
                                 .andExpect(status().isOk())
                                 .andReturn().getResponse().getContentAsString();
        
        Map<String, Object> jsonResponse = objectMapper.readValue(response, new TypeReference<Map<String, Object>>() {});
        token = (String) jsonResponse.get("token");

        userId = (Integer) jsonResponse.get("userId");

    }
    
    @Test
    public void testUploadImage() throws Exception {

        String fileName = "test-image.jpg";
        MockMultipartFile multipartFile = new MockMultipartFile("file", fileName, "image/jpeg", "Contenu du fichier".getBytes());
        
        mockMvc.perform(MockMvcRequestBuilders.multipart("/api/{userId}/images", userId)
                .file(multipartFile)
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("test-image.jpg"))
                .andExpect(jsonPath("$.status").value("done"));

    }

    private Image createTestImage(String fileName, String contentType, String fileContent) throws Exception {
        MockMultipartFile multipartFile = new MockMultipartFile("file", fileName, contentType, fileContent.getBytes());
        
        String response = mockMvc.perform(MockMvcRequestBuilders.multipart("/api/{userId}/images", userId)
                .file(multipartFile)
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        
        return objectMapper.readValue(response, Image.class);
    }

    @Test
    public void testGetImages() throws Exception {

        Image testImage = createTestImage("image1.jpg", "image/jpeg", "Contenu du fichier");

        mockMvc.perform(get("/api/{userId}/images", userId)
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id", equalTo(testImage.getId())))
                .andExpect(jsonPath("$[0].name", equalTo(testImage.getName())));
    }
    
    @Test
    public void testDeleteImage() throws Exception {
        
        Image testImage = createTestImage("image2.jpg", "image/jpeg", "Contenu du fichier");
        
        mockMvc.perform(delete("/api/{userId}/images/{imageId}", userId, testImage.getId())
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        assertFalse(imageRepository.existsById(testImage.getId()));

        
    }



}