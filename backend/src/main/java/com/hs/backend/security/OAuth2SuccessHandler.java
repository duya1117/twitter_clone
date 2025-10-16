package com.hs.backend.security;

import com.hs.backend.entity.User;
import com.hs.backend.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    @Value("${frontend.url}")
    private String frontendUrl;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException, ServletException {

        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();

        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");
        String avatarUrl = oAuth2User.getAttribute("picture");
        String provider = "google";
        String providerId = oAuth2User.getAttribute("sub");

        if (email == null && oAuth2User.getAttribute("login") != null) {
            email = oAuth2User.getAttribute("login") + "@github.local";
            name = oAuth2User.getAttribute("name") != null
                    ? oAuth2User.getAttribute("name")
                    : oAuth2User.getAttribute("login");
            avatarUrl = oAuth2User.getAttribute("avatar_url");
            provider = "github";
            providerId = String.valueOf(oAuth2User.getAttribute("id"));
        }

        User user = null;

        List<User> allUsers = userRepository.findAll();
        for (User u : allUsers) {
            if (providerId != null && provider.equals(u.getProvider()) && providerId.equals(u.getProviderId())) {
                user = u;
                break;
            }
        }

        if (user == null && email != null) {
            user = userRepository.findByEmail(email).orElse(null);
        }

        if (user == null) {
            user = new User();
            user.setEmail(email);
            user.setUsername(generateUsername(email));
            user.setFullName(name != null ? name : "User");
            user.setProfileImageUrl(avatarUrl);
            user.setProvider(provider);
            user.setProviderId(providerId);
            user.setPassword("");
            user.setBio("");
            user = userRepository.save(user);
        }

        if (avatarUrl != null && !avatarUrl.equals(user.getProfileImageUrl())) {
            user.setProfileImageUrl(avatarUrl);
        }

        if (user.getProviderId() == null && providerId != null) {
            user.setProviderId(providerId);
        }

        userRepository.save(user);

        String accessToken = jwtService.generateToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        String targetUrl = UriComponentsBuilder.fromUriString(frontendUrl + "/oauth2/callback")
                .queryParam("token", accessToken)
                .queryParam("refreshToken", refreshToken)
                .build()
                .toUriString();

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }

    private String generateUsername(String email) {
        if (email == null) {
            return "user" + System.currentTimeMillis();
        }

        String base = email.split("@")[0].toLowerCase().replaceAll("[^a-z0-9]", "");
        String username = base;
        int counter = 1;

        while (userRepository.existsByUsername(username)) {
            username = base + counter;
            counter++;
        }

        return username;
    }
}
