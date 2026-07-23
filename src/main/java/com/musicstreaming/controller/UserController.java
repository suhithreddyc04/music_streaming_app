package com.musicstreaming.controller;

import com.musicstreaming.model.User;
import com.musicstreaming.service.RecommendationStrategyFactory;
import com.musicstreaming.service.RecommendationStrategy;
import com.musicstreaming.model.Song;
import com.musicstreaming.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private RecommendationStrategyFactory recommendationFactory;

    @GetMapping("/me")
    public ResponseEntity<User> getCurrentUser() {
        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return ResponseEntity.status(401).build();
        }
        User user = userService.findByUsername(auth.getName());
        if (user == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(user);
    }

    @PutMapping("/me")
    public ResponseEntity<User> updateCurrentUser(@RequestParam(required = false) String email) {
        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return ResponseEntity.status(401).build();
        }
        User user = userService.findByUsername(auth.getName());
        if (user == null) return ResponseEntity.notFound().build();
        if (email != null) user.setEmail(email);
        User updated = userService.save(user);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/recommendations")
    public ResponseEntity<List<Song>> getRecommendations(@RequestParam(defaultValue = "BASIC") String strategyType) {
        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return ResponseEntity.status(401).build();
        }
        User user = userService.findByUsername(auth.getName());
        if (user == null) return ResponseEntity.notFound().build();

        // Using Factory Pattern and Strategy Pattern in conjunction
        RecommendationStrategy strategy = recommendationFactory.getStrategy(strategyType);
        return ResponseEntity.ok(strategy.recommend(user.getId()));
    }
}
