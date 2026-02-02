package com.crm.CRM.controller;


import com.crm.CRM.dto.JwtRequest;
import com.crm.CRM.dto.JwtResponse;
import com.crm.CRM.service.JwtUserDetailsService;
import com.crm.CRM.util.JwtTokenUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private JwtTokenUtil jwtTokenUtil;
    
    @Autowired
    private JwtUserDetailsService userDetailsService;
    
    @PostMapping("/login")
    public ResponseEntity<?> createAuthenticationToken(@Valid @RequestBody JwtRequest authenticationRequest) throws Exception {
        authenticate(authenticationRequest.getUsername(), authenticationRequest.getPassword());
        
        final UserDetails userDetails = userDetailsService.loadUserByUsername(authenticationRequest.getUsername());
        final String token = jwtTokenUtil.generateToken(userDetails);
        
        return ResponseEntity.ok(new JwtResponse(token, userDetails.getUsername()));
    }
    
    @PostMapping("/register")
    public ResponseEntity<?> saveUser(@Valid @RequestBody Map<String, String> user) throws Exception {
        String username = user.get("username");
        String password = user.get("password");
        String email = user.get("email");
        
        if (username == null || password == null || email == null) {
            return ResponseEntity.badRequest().body("Username, password, and email are required");
        }
        
        if (userDetailsService.existsByUsername(username)) {
            return ResponseEntity.badRequest().body("Username already exists");
        }
        
        if (userDetailsService.existsByEmail(email)) {
            return ResponseEntity.badRequest().body("Email already exists");
        }
        
        userDetailsService.save(username, password, email);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "User registered successfully");
        return ResponseEntity.ok(response);
    }
    
    private void authenticate(String username, String password) throws Exception {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
        } 
        catch (DisabledException e) {
            throw new Exception("USER_DISABLED", e);
        } 
        catch (BadCredentialsException e) {
            throw new Exception("INVALID_CREDENTIALS", e);
        }
    }
}

