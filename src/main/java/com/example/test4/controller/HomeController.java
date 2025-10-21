package com.example.test4.controller;

import com.example.test4.service.KeycloakAdminService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Base64;

@Controller
public class HomeController {

    private final KeycloakAdminService keycloakAdminService;

    public HomeController(KeycloakAdminService keycloakAdminService) {
        this.keycloakAdminService = keycloakAdminService;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/userinfo")
    public String userInfo(
            @AuthenticationPrincipal OidcUser oidcUser,
            @RegisteredOAuth2AuthorizedClient("keycloak") OAuth2AuthorizedClient authorizedClient,
            Model model) {

        // ユーザー情報を取得
        String username = oidcUser.getPreferredUsername();
        String email = oidcUser.getEmail();
        String firstName = oidcUser.getGivenName();
        String lastName = oidcUser.getFamilyName();
        
        // アクセストークンを取得
        String accessToken = authorizedClient.getAccessToken().getTokenValue();

        // アクセストークン（JWT）を解析して preferred_username クレームを取得
        try {
            String preferredUsername = extractPreferredUsernameFromToken(accessToken);
            System.out.println("========================================");
            System.out.println("アクセストークンから取得した preferred_username: " + preferredUsername);
            System.out.println("========================================");
        } catch (Exception e) {
            System.err.println("アクセストークンの解析に失敗しました: " + e.getMessage());
            e.printStackTrace();
        }

        // モデルに追加
        model.addAttribute("username", username);
        model.addAttribute("email", email);
        model.addAttribute("firstName", firstName);
        model.addAttribute("lastName", lastName);
        model.addAttribute("accessToken", accessToken);

        return "userinfo";
    }

    /**
     * JWTアクセストークンからpreferred_usernameクレームを抽出
     * @param token JWTトークン
     * @return preferred_usernameの値
     */
    private String extractPreferredUsernameFromToken(String token) throws Exception {
        // JWTは "ヘッダー.ペイロード.署名" の形式
        String[] parts = token.split("\\.");
        if (parts.length < 2) {
            throw new IllegalArgumentException("Invalid JWT token format");
        }

        // ペイロード部分（parts[1]）をBase64デコード
        String payload = new String(Base64.getUrlDecoder().decode(parts[1]));

        // JSONとしてパース
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode jsonNode = objectMapper.readTree(payload);

        // preferred_username クレームを取得
        if (jsonNode.has("preferred_username")) {
            return jsonNode.get("preferred_username").asText();
        } else {
            throw new IllegalArgumentException("preferred_username claim not found in token");
        }
    }

    @PostMapping("/userinfo/update")
    public String updateUserInfo(
            @AuthenticationPrincipal OidcUser oidcUser,
            @RequestParam("email") String newEmail,
            RedirectAttributes redirectAttributes) {

        String username = oidcUser.getPreferredUsername();
        
        // Emailを更新
        boolean success = keycloakAdminService.updateUserEmail(username, newEmail);

        if (success) {
            redirectAttributes.addFlashAttribute("successMessage", "Emailが正常に更新されました。");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Emailの更新に失敗しました。");
        }

        return "redirect:/userinfo";
    }

    @GetMapping("/password-update")
    public String passwordUpdateForm(
            @AuthenticationPrincipal OidcUser oidcUser,
            Model model) {

        String username = oidcUser.getPreferredUsername();
        model.addAttribute("username", username);

        return "password-update";
    }

    @PostMapping("/password-update")
    public String updatePassword(
            @AuthenticationPrincipal OidcUser oidcUser,
            @RequestParam("newPassword") String newPassword,
            RedirectAttributes redirectAttributes) {

        String username = oidcUser.getPreferredUsername();

        // パスワードを更新
        boolean success = keycloakAdminService.updateUserPassword(username, newPassword);

        if (success) {
            redirectAttributes.addFlashAttribute("successMessage", "パスワードが正常に更新されました。");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "パスワードの更新に失敗しました。");
        }

        return "redirect:/password-update";
    }

    @GetMapping("/logout")
    public String logout() {
        return "redirect:/";
    }
}

