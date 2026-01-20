package com.quest.etna.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.quest.etna.config.ImageStorageService;
import com.quest.etna.config.JwtUserDetailsService;
import com.quest.etna.model.ErrorResponse;
import com.quest.etna.model.Image;
import com.quest.etna.model.User;
import com.quest.etna.repositories.ImageRepository;
import com.quest.etna.repositories.UserRepository;
import com.quest.etna.response.ImageResponse;


@RestController
@RequestMapping("/api")
public class ImageController {

    @Autowired
    private ImageRepository imageRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ImageStorageService imageStorageService;

    @Autowired
    private JwtUserDetailsService jwtUserDetailsService;

    @PostMapping("/{userId}/images")
    @PreAuthorize("hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<?> uploadImage(@RequestPart MultipartFile file, @PathVariable Integer userId, Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String fileName = StringUtils.cleanPath(file.getOriginalFilename());
        Optional<User> optionalUser = userRepository.findById(userId);

        if (!optionalUser.isPresent()) {
            return ResponseEntity.badRequest().body(new ErrorResponse("Utilisateur non trouvé"));
        }
        User user = optionalUser.get();

         // Check if the image already exists
         Optional<Image> optionalImage = imageRepository.findByName(fileName);
         if (optionalImage.isPresent()) {
             return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse("Cette image existe déjà"));
         }

        String path = imageStorageService.save(file);
        Image image = new Image(fileName, path);
        image.setUser(user);
        Image imageSaved = imageRepository.save(image);

        ImageResponse imageResponse = new ImageResponse(imageSaved.getId(), imageSaved.getName(), imageSaved.getPath(), "done");

        return new ResponseEntity<>(imageResponse, HttpStatus.CREATED);
    }

    @GetMapping("/{userId}/images")
    @PreAuthorize("hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<?> getImages(@PathVariable Integer userId, Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        List<Image> images = imageRepository.findByUserId(userId);
        
        return new ResponseEntity<>(images, HttpStatus.OK);
    }


    @PutMapping("/{userId}/images/{id}")
    @PreAuthorize("hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<?> updateImage(@PathVariable Integer userId, @PathVariable Integer id, @RequestPart MultipartFile file, Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        Optional<Image> optionalImage = imageRepository.findById(id);
        if (!optionalImage.isPresent()) {
            return new ResponseEntity<>(new ErrorResponse("Image not found"), HttpStatus.NOT_FOUND);
        }
        Image image = optionalImage.get();
        User currentUser = jwtUserDetailsService.getCurrentUser(authentication);
        if (currentUser.getRole() != User.UserRole.ROLE_ADMIN && !currentUser.getId().equals(image.getUser().getId())) {
            return new ResponseEntity<>(new ErrorResponse("Access Denied"), HttpStatus.FORBIDDEN);
        }
        String fileName = StringUtils.cleanPath(file.getOriginalFilename());
        String path = imageStorageService.save(file);
        image.setName(fileName);
        image.setPath(path);
        Image updatedImage = imageRepository.save(image);
        
        return new ResponseEntity<>(updatedImage, HttpStatus.OK);
    }

    @DeleteMapping("/{userId}/images/{id}")
    @PreAuthorize("hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<?> deleteImage(@PathVariable Integer id, @PathVariable Integer userId,  Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        Optional<Image> optionalImage = imageRepository.findById(id);
        if (!optionalImage.isPresent()) {
            return new ResponseEntity<>(new ErrorResponse("Image not found"), HttpStatus.NOT_FOUND);
        }
        Image image = optionalImage.get();
        User currentUser = jwtUserDetailsService.getCurrentUser(authentication);
        if (currentUser.getRole() != User.UserRole.ROLE_ADMIN && !currentUser.getId().equals(image.getUser().getId())) {
            return new ResponseEntity<>(new ErrorResponse("Access Denied"), HttpStatus.FORBIDDEN);
        }
        imageRepository.delete(image);
        return ResponseEntity.noContent().build();
    }
    
}
