package com.quest.etna.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quest.etna.config.JwtTokenUtil;
import com.quest.etna.model.ErrorResponse;
import com.quest.etna.model.JwtResponse;
import com.quest.etna.model.JwtUserDetails;
import com.quest.etna.model.User;
import com.quest.etna.model.UserDetails;
import com.quest.etna.model.User.UserRole;
import com.quest.etna.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import io.jsonwebtoken.ExpiredJwtException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;


import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;



import java.util.Optional;

@RestController
@RequestMapping("/api")
public class AuthenticationController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;
    @Autowired
   
    UserDetailsService jwtUserDetailsService;

    @Autowired
    private com.quest.etna.config.JwtUserDetailsService JwtUserDetailsService;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        if (user.getPassword() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse("Password field is required"));
        }
        if (user.getUsername() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse("Username field is required"));
        }
        Optional<User> existingUser = userRepository.findByUsername(user.getUsername());

        if (existingUser.isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse("Username already exists"));
        }

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        user.setPassword(encoder.encode(user.getPassword()));
        user.setRole(UserRole.ROLE_USER);
        userRepository.save(user);

        UserDetails userDetails = new UserDetails(user.getUsername(), UserRole.ROLE_USER);
        try { 
            return ResponseEntity.status(HttpStatus.CREATED).body(userDetails);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse("Problème avec la génération de votre json"));
        }
    }

    @PostMapping("/authenticate")
    @ResponseBody
    public ResponseEntity<?> authenticate(@RequestBody User user) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword())
            );
            final JwtUserDetails userDetails = (JwtUserDetails) authentication.getPrincipal();
            final String token = jwtTokenUtil.generateToken(userDetails);
            final Integer userId = userDetails.getUserId(); // Use the getUserId() method
            return ResponseEntity.ok(new JwtResponse(token, userId)); // Include the user's ID in the response
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse("Vous n'êtes pas enregistré"));
        }
        }
    


        @GetMapping("/me")
        @PreAuthorize("isAuthenticated()")
        public ResponseEntity<?> getUserDetails() {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse("L'objet Authentication est nul"));
            }
               // Récupérer l'ID de l'utilisateur connecté à partir de l'objet Authentication
Integer currentUserId = ((JwtUserDetails) authentication.getPrincipal()).user.getId();


    
            if (authentication != null && authentication.getPrincipal() instanceof JwtUserDetails) {
                JwtUserDetails userDetails = (JwtUserDetails) authentication.getPrincipal();
                UserDetails response = new UserDetails(userDetails.getUsername(), userDetails.getRole());
        
                try {
                    return ResponseEntity.ok(response);
                } catch (Exception e) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse("Erreur lors de la sérialisation de l'objet en JSON"));
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse("Jeton JWT invalide ou manquant"));
            }
        }
        
        @PutMapping("/me")
  @PreAuthorize("hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
public ResponseEntity<?> updateCurrentUser(@RequestBody User userDetails, Authentication authentication) {
    if (authentication == null) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }


    User currentUser = JwtUserDetailsService.getCurrentUser(authentication);
    if (currentUser == null) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }

    // Mise à jour du nom d'utilisateur (username) si présent dans la requête
    if (userDetails.getUsername() != null) {
        currentUser.setUsername(userDetails.getUsername());
    }

    // Mise à jour du mot de passe si présent dans la requête
    if (userDetails.getPassword() != null) {
        currentUser.setPassword(passwordEncoder.encode(userDetails.getPassword()));
    }

    User updatedUser = userRepository.save(currentUser);
    updatedUser.setPassword(null); // Retirer le mot de passe
    return new ResponseEntity<>(updatedUser, HttpStatus.OK);
}
}
    
