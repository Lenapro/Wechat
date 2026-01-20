package com.quest.etna.controller;

import com.quest.etna.config.JwtUserDetailsService;
import com.quest.etna.exception.ResourceNotFoundException;
import com.quest.etna.model.ErrorResponse;
import com.quest.etna.model.User;
import com.quest.etna.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.stream.StreamSupport;
import java.util.stream.Collectors;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.Authentication;


@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JwtUserDetailsService jwtUserDetailsService;
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @GetMapping("/")
    @Secured("IS_AUTHENTICATED")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    public ResponseEntity<List<User>> getAllUsers() {
 
    List<User> users = StreamSupport.stream(userRepository.findAll().spliterator(), false)
            .peek(user -> user.setPassword(null)) 
            .collect(Collectors.toList());
    return new ResponseEntity<>(users, HttpStatus.OK);
}


    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<?> getUserById(@PathVariable(value = "id") Integer id,Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        try {
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new NoSuchElementException("User not found with id=" + id));
            user.setPassword(null); 
            return ResponseEntity.ok(user);
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse("User not found with id=" + id));
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<?> updateUser(@PathVariable(value = "id") Integer id,
                                         @RequestBody User userDetails,
                                         Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    
        User currentUser = jwtUserDetailsService.getCurrentUser(authentication);
        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    
        try {
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id=" + id));
            if (currentUser.getRole() == User.UserRole.ROLE_USER && !user.equals(currentUser)) {
                return new ResponseEntity<>(HttpStatus.FORBIDDEN);
            }
    
            if (userDetails.getUsername() != null) {
                user.setUsername(userDetails.getUsername());
            }

            if (userDetails.getPassword() != null) {
                user.setPassword(passwordEncoder.encode(userDetails.getPassword()));
            }
    
            if (currentUser.getRole() == User.UserRole.ROLE_ADMIN) {
                user.setRole(userDetails.getRole());
            }
            User updatedUser = userRepository.save(user);
            updatedUser.setPassword(null); // Retirer le mot de passe
            return new ResponseEntity<>(updatedUser, HttpStatus.OK);
        } catch (ResourceNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse("Cet User n'existe pas"));
        }
    }
    
    @DeleteMapping("/{id}")
    @Secured("IS_AUTHENTICATED")
    @PreAuthorize("hasRole('ROLE_ADMIN','ROLE_USER')")
    public ResponseEntity<Map<String, Boolean>> deleteUser(@PathVariable(value = "id") Integer id, Authentication authentication) {
        User currentUser = jwtUserDetailsService.getCurrentUser(authentication);
        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
        try {
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id=" + id));
    
            if (currentUser.getRole() == User.UserRole.ROLE_USER) {
            
                if (!user.equals(currentUser)) {
                  
                    return new ResponseEntity<>(HttpStatus.FORBIDDEN);
                }
            }
    
            userRepository.delete(user);
            Map<String, Boolean> response = new HashMap<>();
            response.put("success", true);
            return ResponseEntity.status(HttpStatus.OK).body(response);
        } catch (ResourceNotFoundException ex) {
            Map<String, Boolean> response = new HashMap<>();
            response.put("success", false);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (Exception ex) {
            Map<String, Boolean> response = new HashMap<>();
            response.put("success", false);
            return ResponseEntity.ok(response);
        }
    }
    
    
    
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Object> handleAuthenticationException(AuthenticationException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

}



