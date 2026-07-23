package com.musicstreaming.controller;

import com.musicstreaming.facade.DashboardFacade;
import com.musicstreaming.model.User;
import com.musicstreaming.service.SongService;
import com.musicstreaming.service.PlaylistService;
import com.musicstreaming.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class HomeController {

    @Autowired
    private DashboardFacade dashboardFacade;

    @Autowired
    private UserService userService;

    @Autowired
    private PlaylistService playlistService;

    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, 
            @RequestParam(required = false, defaultValue = "false") boolean loginSuccess,
            @RequestParam(required = false, defaultValue = "false") boolean registrationSuccess,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String role) {
            
        // Using Facade Pattern to simplify dashboard population
        dashboardFacade.populateDashboardModel(model, loginSuccess, registrationSuccess, username, role);
        model.addAttribute("isPlaylistView", false);

        return "dashboard";
    }

    @GetMapping("/dashboard/playlist/{id}")
    public String dashboardPlaylist(@PathVariable Long id, Model model) {
        dashboardFacade.populateDashboardModel(model, false, false, null, null);
        // Overwrite the "songs" list in the model with only the playlist's songs
        model.addAttribute("songs", playlistService.getSongsInPlaylist(id));
        model.addAttribute("isPlaylistView", true);
        model.addAttribute("currentPlaylist", playlistService.getPlaylistById(id));
        return "dashboard";
    }

    @GetMapping("/songs")
    public String songs(Model model) {
        return "redirect:/dashboard";
    }

    @GetMapping("/playlists")
    public String playlists(Model model) {
        return "redirect:/dashboard";
    }

    @GetMapping("/profile")
    public String profile(Model model) {
        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return "redirect:/login.html";
        }
        User user = userService.findByUsername(auth.getName());
        if (user == null) {
            return "redirect:/login.html";
        }
        model.addAttribute("user", user);
        return "profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@RequestParam String email, @RequestParam(required = false) String password, Model model) {
        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return "redirect:/login.html";
        }
        User user = userService.findByUsername(auth.getName());
        if (user == null) {
            return "redirect:/login.html";
        }
        user.setEmail(email);
        if (password != null && !password.isBlank()) {
            user.setPassword(new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode(password));
        }
        userService.save(user);
        model.addAttribute("user", user);
        model.addAttribute("message", "Profile updated successfully");
        return "profile";
    }
}
