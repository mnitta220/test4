package com.example.test4.service;

import org.keycloak.admin.client.Keycloak;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KeycloakAdminService {

    private final Keycloak keycloak;

    @Value("${keycloak.admin.target-realm}")
    private String targetRealm;

    public KeycloakAdminService(Keycloak keycloak) {
        this.keycloak = keycloak;
    }

    /**
     * ユーザーのEmailを更新する
     * @param username ユーザー名
     * @param newEmail 新しいEmail
     * @return 成功した場合はtrue
     */
    public boolean updateUserEmail(String username, String newEmail) {
        try {
            // ユーザー名からユーザーを検索
            List<UserRepresentation> users = keycloak.realm(targetRealm)
                    .users()
                    .search(username, true);

            if (users.isEmpty()) {
                return false;
            }

            UserRepresentation user = users.get(0);
            String userId = user.getId();

            // Emailを更新
            user.setEmail(newEmail);
            user.setEmailVerified(true);

            // Keycloakに更新を送信
            keycloak.realm(targetRealm)
                    .users()
                    .get(userId)
                    .update(user);

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * ユーザーのパスワードを更新する
     * @param username ユーザー名
     * @param newPassword 新しいパスワード
     * @return 成功した場合はtrue
     */
    public boolean updateUserPassword(String username, String newPassword) {
        try {
            // ユーザー名からユーザーを検索
            List<UserRepresentation> users = keycloak.realm(targetRealm)
                    .users()
                    .search(username, true);

            if (users.isEmpty()) {
                return false;
            }

            UserRepresentation user = users.get(0);
            String userId = user.getId();

            // パスワードの認証情報を作成
            CredentialRepresentation credential = new CredentialRepresentation();
            credential.setType(CredentialRepresentation.PASSWORD);
            credential.setValue(newPassword);
            credential.setTemporary(false);

            // Keycloakにパスワード更新を送信
            keycloak.realm(targetRealm)
                    .users()
                    .get(userId)
                    .resetPassword(credential);

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}

