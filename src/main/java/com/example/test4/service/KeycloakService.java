package com.example.test4.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class KeycloakService {

    @Value("${keycloak.server-url}")
    private String serverUrl;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${keycloak.admin-username}")
    private String adminUsername;

    @Value("${keycloak.admin-password}")
    private String adminPassword;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 管理者用アクセストークンを取得
     */
    private String getAdminAccessToken() throws Exception {
        String url = serverUrl + "/realms/master/protocol/openid-connect/token";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "password");
        body.add("client_id", "admin-cli");
        body.add("username", adminUsername);
        body.add("password", adminPassword);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);

        if (response.getStatusCode() == HttpStatus.OK) {
            JsonNode jsonNode = objectMapper.readTree(response.getBody());
            return jsonNode.get("access_token").asText();
        }

        throw new RuntimeException("Failed to get admin access token");
    }

    /**
     * ユーザーのアクセストークンを取得
     * @param username ユーザー名
     * @param password パスワード
     * @return アクセストークン
     */
    public String getUserAccessToken(String username, String password) throws Exception {
        String url = serverUrl + "/realms/" + realm + "/protocol/openid-connect/token";

        System.out.println("========================================");
        System.out.println("アクセストークン取得を試行:");
        System.out.println("URL: " + url);
        System.out.println("Client ID: test4-client");
        System.out.println("Username: " + username);
        System.out.println("========================================");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "password");
        body.add("client_id", "test4-client");
        body.add("username", username);
        body.add("password", password);

        try {
            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                JsonNode jsonNode = objectMapper.readTree(response.getBody());
                System.out.println("✅ アクセストークンの取得に成功しました");
                return jsonNode.get("access_token").asText();
            }

            throw new RuntimeException("Failed to get user access token: " + response.getStatusCode());
        } catch (Exception e) {
            System.err.println("❌ アクセストークンの取得に失敗しました:");
            System.err.println("エラー: " + e.getMessage());
            throw new RuntimeException("アクセストークンの取得に失敗しました。Keycloakの設定を確認してください。\n" +
                    "1. Client ID 'test4-client' が存在するか確認\n" +
                    "2. 'Direct Access Grants Enabled' が有効になっているか確認\n" +
                    "3. ユーザー名とパスワードが正しいか確認", e);
        }
    }

    /**
     * ユーザー名からユーザーIDを取得
     */
    private String getUserId(String username, String accessToken) throws Exception {
        String url = serverUrl + "/admin/realms/" + realm + "/users?username=" + username + "&exact=true";

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);

        HttpEntity<String> request = new HttpEntity<>(headers);
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, request, String.class);

        if (response.getStatusCode() == HttpStatus.OK) {
            JsonNode users = objectMapper.readTree(response.getBody());
            if (users.isArray() && users.size() > 0) {
                return users.get(0).get("id").asText();
            }
        }

        throw new RuntimeException("User not found: " + username);
    }

    /**
     * ユーザー情報を取得
     */
    public Map<String, String> getUserInfo(String username) {
        try {
            String accessToken = getAdminAccessToken();
            String userId = getUserId(username, accessToken);

            String url = serverUrl + "/admin/realms/" + realm + "/users/" + userId;

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);

            HttpEntity<String> request = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, request, String.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                JsonNode user = objectMapper.readTree(response.getBody());

                Map<String, String> userInfo = new HashMap<>();
                userInfo.put("username", user.has("username") ? user.get("username").asText() : "");
                userInfo.put("email", user.has("email") ? user.get("email").asText() : "");
                userInfo.put("firstName", user.has("firstName") ? user.get("firstName").asText() : "");
                userInfo.put("lastName", user.has("lastName") ? user.get("lastName").asText() : "");

                return userInfo;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return new HashMap<>();
    }

    /**
     * ユーザーのEmailを更新
     */
    public boolean updateUserEmail(String username, String newEmail) {
        try {
            String accessToken = getAdminAccessToken();
            String userId = getUserId(username, accessToken);

            String url = serverUrl + "/admin/realms/" + realm + "/users/" + userId;

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> updateData = new HashMap<>();
            updateData.put("email", newEmail);
            updateData.put("emailVerified", true);

            HttpEntity<String> request = new HttpEntity<>(objectMapper.writeValueAsString(updateData), headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.PUT, request, String.class);

            return response.getStatusCode() == HttpStatus.NO_CONTENT;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * ユーザーのパスワードを更新
     */
    public boolean updateUserPassword(String username, String newPassword) {
        try {
            String accessToken = getAdminAccessToken();
            String userId = getUserId(username, accessToken);

            String url = serverUrl + "/admin/realms/" + realm + "/users/" + userId + "/reset-password";

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> credential = new HashMap<>();
            credential.put("type", "password");
            credential.put("value", newPassword);
            credential.put("temporary", false);

            HttpEntity<String> request = new HttpEntity<>(objectMapper.writeValueAsString(credential), headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.PUT, request, String.class);

            return response.getStatusCode() == HttpStatus.NO_CONTENT;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * アクセストークンからpreferred_usernameを抽出
     */
    public String extractPreferredUsername(String accessToken) {
        try {
            String[] parts = accessToken.split("\\.");
            if (parts.length < 2) {
                return null;
            }

            String payload = new String(java.util.Base64.getUrlDecoder().decode(parts[1]));
            JsonNode jsonNode = objectMapper.readTree(payload);

            if (jsonNode.has("preferred_username")) {
                return jsonNode.get("preferred_username").asText();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
}

