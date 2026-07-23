package com.musicstreaming.controller;

import com.musicstreaming.model.User;
import com.musicstreaming.model.Role;
import com.musicstreaming.service.UserService;
import com.musicstreaming.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public String register(@RequestParam String username, @RequestParam String password, @RequestParam String email,
            @RequestParam Role role, Model model) {
        try {
            User user = userService.registerUser(username, password, email, role);
            model.addAttribute("registrationSuccess", true);
            model.addAttribute("username", username);
            model.addAttribute("role", role);
            return "redirect:/dashboard?registrationSuccess=true&username=" + username + "&role=" + role;
        } catch (RuntimeException ex) {
            model.addAttribute("error", "Registration failed: " + ex.getMessage());
            return "redirect:/register.html?error=" + ex.getMessage();
        }
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestParam String username, @RequestParam String password) {
        User user = userService.findByUsername(username);
        if (user != null && passwordEncoder.matches(password, user.getPassword())) {
            String token = jwtUtil.generateToken(username);
            return ResponseEntity.ok(token);
        }
        return ResponseEntity.badRequest().body("Invalid credentials");
    }
}