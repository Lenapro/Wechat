package com.quest.etna.controller;

import com.quest.etna.config.JwtUserDetailsService;
import com.quest.etna.model.Address;
import com.quest.etna.model.ErrorResponse;
import com.quest.etna.model.User;
import com.quest.etna.repositories.AddressRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/address")
public class AddressController {

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private JwtUserDetailsService jwtUserDetailsService;

    @GetMapping
    @PreAuthorize("hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<?> getAllAddresses(Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        
        User currentUser = jwtUserDetailsService.getCurrentUser(authentication);
        if (currentUser.getRole() == User.UserRole.ROLE_ADMIN) {
            List<Address> addresses = addressRepository.findAll();
            return new ResponseEntity<>(addresses, HttpStatus.OK);
        }
        List<Address> addresses = addressRepository.findByUser(currentUser);
        return new ResponseEntity<>(addresses, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<?> getAddressById(@PathVariable Integer id, Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        
        Optional<Address> address = addressRepository.findById(id);
        User currentUser = jwtUserDetailsService.getCurrentUser(authentication);
        if (address.isPresent()) {
            if (currentUser.getRole() == User.UserRole.ROLE_ADMIN || currentUser.getId().equals(address.get().getUser().getId())) {
                return new ResponseEntity<>(address.get(), HttpStatus.OK);
            }
            return new ResponseEntity<>(new ErrorResponse("Access Denied"), HttpStatus.FORBIDDEN);
        }
        return new ResponseEntity<>(new ErrorResponse("Cette addresse n'existe pas"),HttpStatus.NOT_FOUND);
    }
    

    @PostMapping
    @PreAuthorize("hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<?> createAddress(@RequestBody Address address, Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        
        User currentUser = jwtUserDetailsService.getCurrentUser(authentication);
        address.setUser(currentUser);
        Address createdAddress = addressRepository.save(address);
        return new ResponseEntity<>(createdAddress, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<?> updateAddress(@PathVariable Integer id, @RequestBody Address updatedAddress, Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        
        Optional<Address> existingAddress = addressRepository.findById(id);
        User currentUser = jwtUserDetailsService.getCurrentUser(authentication);
        if (existingAddress.isPresent()) {
            Address address = existingAddress.get();
            if (currentUser.getRole() == User.UserRole.ROLE_ADMIN || currentUser.getId().equals(address.getUser().getId())) {
                if (updatedAddress.getStreet() != null) {
                    address.setStreet(updatedAddress.getStreet());
                }
                if (updatedAddress.getPostalCode() != null) {
                    address.setPostalCode(updatedAddress.getPostalCode());
                }
                if (updatedAddress.getCity() != null) {
                    address.setCity(updatedAddress.getCity());
                }
                if (updatedAddress.getCountry() != null) {
                    address.setCountry(updatedAddress.getCountry());
                }
                Address updated = addressRepository.save(address);
                return new ResponseEntity<>(updated, HttpStatus.OK);
            }
            return new ResponseEntity<>(new ErrorResponse("Access Denied"), HttpStatus.FORBIDDEN);
        }
        return new ResponseEntity<>(new ErrorResponse("Cette adresse n'existe pas"), HttpStatus.NOT_FOUND);
    }
    

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<?> deleteAddress(@PathVariable Integer id, Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    
        Optional<Address> existingAddress = addressRepository.findById(id);
        User currentUser = jwtUserDetailsService.getCurrentUser(authentication);
    
        if (existingAddress.isPresent()) {
            Address address = existingAddress.get();
            if (currentUser.getRole() == User.UserRole.ROLE_ADMIN || currentUser.getId().equals(address.getUser().getId())) {
                addressRepository.delete(address);
                return new ResponseEntity<>(Collections.singletonMap("success", true), HttpStatus.OK);
            }
            return new ResponseEntity<>(new ErrorResponse("Access Denied"), HttpStatus.FORBIDDEN);
        }
        return new ResponseEntity<>(Collections.singletonMap("success", false), HttpStatus.OK);
    }
    


} 