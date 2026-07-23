package com.musicstreaming.facade;

import com.musicstreaming.model.User;
import com.musicstreaming.service.PlaylistService;
import com.musicstreaming.service.SongService;
import com.musicstreaming.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;

@Component
public class DashboardFacade {

    private final SongService songService;
    private final PlaylistService playlistService;
    private final UserService userService;

    @Autowired
    public DashboardFacade(SongService songService, PlaylistService playlistService, UserService userService) {
        this.songService = songService;
        this.playlistService = playlistService;
        this.userService = userService;
    }

    public void populateDashboardModel(Model model, boolean loginSuccess, boolean registrationSuccess, String username, String role) {
        String authUsername = "Guest";
        String authRole = "GUEST";

        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
            authUsername = auth.getName();
            User user = userService.findByUsername(authUsername);
            if (user != null && user.getRole() != null) {
                authRole = user.getRole().name();
            }
        }

        model.addAttribute("username", authUsername);
        model.addAttribute("role", authRole);
        model.addAttribute("isArtist", "ARTIST".equals(authRole));
        model.addAttribute("isAdmin", "ADMIN".equals(authRole));
        model.addAttribute("isListener", "LISTENER".equals(authRole));
        model.addAttribute("loginSuccess", loginSuccess);
        model.addAttribute("registrationSuccess", registrationSuccess);
        model.addAttribute("newUsername", username);
        model.addAttribute("newRole", role);

        model.addAttribute("songs", songService.getAllSongs());
        model.addAttribute("playlists", playlistService.getAllPlaylists());
    }
}
