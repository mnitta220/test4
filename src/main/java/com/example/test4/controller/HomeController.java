package com.example.test4.controller;

import com.example.test4.service.KeycloakService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
public class HomeController {

    private final KeycloakService keycloakService;

    public HomeController(KeycloakService keycloakService) {
        this.keycloakService = keycloakService;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @PostMapping("/login")
    public String login(
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        try {
            // Keycloakからアクセストークンを取得
            String accessToken = keycloakService.getUserAccessToken(username, password);
            
            // セッションに保存
            session.setAttribute("username", username);
            session.setAttribute("password", password);
            session.setAttribute("accessToken", accessToken);
            session.setAttribute("loggedIn", true);

            return "redirect:/userinfo";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "ログインに失敗しました: " + e.getMessage());
            return "redirect:/";
        }
    }

    @GetMapping("/userinfo")
    public String userInfo(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        String username = (String) session.getAttribute("username");
        String accessToken = (String) session.getAttribute("accessToken");
        Boolean loggedIn = (Boolean) session.getAttribute("loggedIn");

        if (loggedIn == null || !loggedIn || username == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "ログインしてください。");
            return "redirect:/";
        }

        // Keycloakからユーザー情報を取得
        Map<String, String> userInfo = keycloakService.getUserInfo(username);

        model.addAttribute("username", userInfo.getOrDefault("username", username));
        model.addAttribute("email", userInfo.getOrDefault("email", ""));
        model.addAttribute("firstName", userInfo.getOrDefault("firstName", ""));
        model.addAttribute("lastName", userInfo.getOrDefault("lastName", ""));
        model.addAttribute("accessToken", accessToken != null ? accessToken : "トークンが取得できませんでした");

        // アクセストークンからpreferred_usernameを抽出して出力
        if (accessToken != null) {
            String preferredUsername = keycloakService.extractPreferredUsername(accessToken);
            System.out.println("========================================");
            System.out.println("アクセストークンから取得した preferred_username: " + preferredUsername);
            System.out.println("========================================");
        }

        return "userinfo";
    }

    @PostMapping("/userinfo/update")
    public String updateUserInfo(
            HttpSession session,
            @RequestParam("email") String newEmail,
            RedirectAttributes redirectAttributes) {

        String username = (String) session.getAttribute("username");
        Boolean loggedIn = (Boolean) session.getAttribute("loggedIn");

        if (loggedIn == null || !loggedIn || username == null) {
            return "redirect:/";
        }

        // Emailを更新
        boolean success = keycloakService.updateUserEmail(username, newEmail);

        if (success) {
            redirectAttributes.addFlashAttribute("successMessage", "Emailが正常に更新されました。");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Emailの更新に失敗しました。");
        }

        return "redirect:/userinfo";
    }

    @GetMapping("/password-update")
    public String passwordUpdateForm(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        String username = (String) session.getAttribute("username");
        Boolean loggedIn = (Boolean) session.getAttribute("loggedIn");

        if (loggedIn == null || !loggedIn || username == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "ログインしてください。");
            return "redirect:/";
        }

        model.addAttribute("username", username);
        return "password-update";
    }

    @PostMapping("/password-update")
    public String updatePassword(
            HttpSession session,
            @RequestParam("newPassword") String newPassword,
            RedirectAttributes redirectAttributes) {

        String username = (String) session.getAttribute("username");
        Boolean loggedIn = (Boolean) session.getAttribute("loggedIn");

        if (loggedIn == null || !loggedIn || username == null) {
            return "redirect:/";
        }

        // パスワードを更新
        boolean success = keycloakService.updateUserPassword(username, newPassword);

        if (success) {
            redirectAttributes.addFlashAttribute("successMessage", "パスワードが正常に更新されました。");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "パスワードの更新に失敗しました。");
        }

        return "redirect:/password-update";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
