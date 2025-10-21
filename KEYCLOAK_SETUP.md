# Keycloak設定ガイド - test4プロジェクト

## ⚠️ 「401 Unauthorized」エラーが発生する場合

このエラーは、Keycloakの`test4-client`設定が正しくないことが原因です。以下の手順で設定してください。

---

## 📋 完全な設定手順

### 1. Keycloak管理コンソールにアクセス

1. ブラウザで `http://localhost:8080` にアクセス
2. 「Administration Console」をクリック
3. 管理者でログイン（デフォルト: `admin` / `admin` または `admin` / `password`）

---

### 2. Realm「demo」を作成

1. 左上の「Master」をクリック
2. 「Create Realm」をクリック
3. **Realm name**: `demo` と入力
4. 「Create」をクリック

**✅ 確認**: 左上に「demo」と表示されていることを確認

---

### 3. Client「test4-client」を作成

#### 🔹 Keycloak 20以降（新しいバージョン）の場合

1. 左メニューから「**Clients**」をクリック
2. 「**Create client**」ボタンをクリック

3. **Step 1: General Settings**
   - **Client type**: `OpenID Connect` を選択
   - **Client ID**: `test4-client` と入力
   - 「**Next**」をクリック

4. **Step 2: Capability config** ⚠️ **重要！**
   - **Client authentication**: `OFF` にする（重要！）
   - **Authorization**: `OFF` のまま
   - **Authentication flow**:
     - ☑️ **Standard flow** - チェックを入れる
     - ☑️ **Direct access grants** - **必ずチェックを入れる！** ← 最重要！
     - ☑️ **Implicit flow** - チェックを入れる（オプション）
   - 「**Next**」をクリック

5. **Step 3: Login settings**
   - すべて空欄のまま
   - 「**Save**」をクリック

#### 🔹 Keycloak 19以前（古いバージョン）の場合

1. 左メニューから「**Clients**」をクリック
2. 右上の「**Create**」ボタンをクリック

3. **Add Client画面**
   - **Client ID**: `test4-client` と入力
   - **Client Protocol**: `openid-connect` を選択
   - 「**Save**」をクリック

4. **Settings タブ** ⚠️ **重要！**
   - **Access Type**: `public` を選択（重要！）
   - **Standard Flow Enabled**: `ON`
   - **Implicit Flow Enabled**: `ON`（オプション）
   - **Direct Access Grants Enabled**: `ON` ← **最重要！必ずON！**
   - **Service Accounts Enabled**: `OFF`
   - **Authorization Enabled**: `OFF`
   - **Valid Redirect URIs**: `*` （開発用）
   - **Web Origins**: `*` （開発用）
   - 「**Save**」をクリック

---

### 4. 設定を確認

作成した`test4-client`の設定を確認：

#### Keycloak 20以降:
1. Clients → `test4-client` をクリック
2. **Settings** タブで以下を確認:
   - **Client authentication**: `OFF` になっているか
3. **Advanced** タブ（または **Capability config** タブ）で以下を確認:
   - **Direct access grants**: `Enabled` になっているか ← **最重要！**

#### Keycloak 19以前:
1. Clients → `test4-client` をクリック
2. **Settings** タブで以下を確認:
   - **Access Type**: `public`
   - **Direct Access Grants Enabled**: `ON` ← **最重要！**

---

### 5. テストユーザーを作成

1. 左メニューから「**Users**」をクリック
2. 「**Add user**」（または「**Create new user**」）をクリック

3. **ユーザー情報を入力**:
   - **Username**: `testuser` （例）
   - **Email**: `test@example.com` （例）
   - **First name**: `Test` （例）
   - **Last name**: `User` （例）
   - **Email verified**: `ON` にする
   - 「**Create**」（または「**Save**」）をクリック

4. **Credentials（認証情報）タブ**をクリック:
   - 「**Set password**」をクリック
   - **Password**: `password123` （例）
   - **Password confirmation**: `password123` （例）
   - **Temporary**: `OFF` にする ← **重要！**（これをOFFにしないとログイン時にパスワード変更を求められます）
   - 「**Save**」または「**Set password**」をクリック

---

### 6. application.yml を確認

`src/main/resources/application.yml` の設定を確認：

```yaml
server:
  port: 8090

spring:
  application:
    name: test4
  thymeleaf:
    cache: false

keycloak:
  server-url: http://localhost:8080
  realm: demo
  admin-username: admin
  admin-password: password  # ←Keycloak管理者のパスワード
```

---

## ✅ 動作確認手順

1. **Keycloakサーバーが起動していることを確認**
   ```
   http://localhost:8080
   ```

2. **アプリケーションを起動**
   ```bash
   cd D:\dev\ur\test4
   mvn spring-boot:run
   ```

3. **ブラウザでアクセス**
   ```
   http://localhost:8090
   ```

4. **ログイン**
   - Username: `testuser`
   - Password: `password123`
   - 「ログイン」ボタンをクリック

5. **コンソールで確認**
   ```
   ========================================
   アクセストークン取得を試行:
   URL: http://localhost:8080/realms/demo/protocol/openid-connect/token
   Client ID: test4-client
   Username: testuser
   ========================================
   ✅ アクセストークンの取得に成功しました
   ```

---

## 🔧 トラブルシューティング

### ❌ 「401 Unauthorized」エラー

**原因**: Direct Access Grantsが有効になっていない

**解決方法**:
1. Keycloak管理コンソールで `test4-client` を開く
2. **Settings** タブまたは **Capability config** で確認
3. **Direct access grants** が `Enabled` または `ON` になっているか確認
4. なっていない場合は有効にして「Save」
5. アプリケーションを再起動して再度ログイン

### ❌ 「Client not found」エラー

**原因**: Client ID が間違っているか、Clientが存在しない

**解決方法**:
1. Keycloak管理コンソールで `demo` Realmが選択されているか確認
2. Clients一覧に `test4-client` が存在するか確認
3. 存在しない場合は上記手順3に従って作成

### ❌ 「Invalid user credentials」エラー

**原因**: ユーザー名またはパスワードが間違っている

**解決方法**:
1. Keycloak管理コンソールで Users → ユーザー名 を確認
2. Credentials タブでパスワードを再設定
3. **Temporary** を `OFF` にすることを忘れずに

### ❌ 「Client secret required」エラー

**原因**: Client authentication が ON になっている

**解決方法**:
1. `test4-client` の Settings で **Client authentication** を `OFF` にする
2. または **Access Type** を `public` にする

---

## 📝 チェックリスト

設定が正しいか以下をチェックしてください：

- [ ] Keycloakサーバーが `http://localhost:8080` で起動している
- [ ] Realm `demo` が作成されている
- [ ] Client `test4-client` が作成されている
- [ ] `test4-client` の **Direct Access Grants Enabled** が `ON` になっている
- [ ] `test4-client` の **Client authentication** が `OFF` になっている（またはAccess Typeが`public`）
- [ ] テストユーザーが作成されている
- [ ] ユーザーのパスワードが設定されている（Temporary: OFF）
- [ ] `application.yml` の設定が正しい

---

## 📚 参考情報

### Resource Owner Password Credentials Grant とは

このアプリケーションは、OAuth2の「Resource Owner Password Credentials Grant」フローを使用しています。
このフローでは、ユーザー名とパスワードを直接Keycloakに送信してアクセストークンを取得します。

このフローを使用するには、Keycloakで **Direct Access Grants** を有効にする必要があります。

### 本番環境での注意

このフローは学習・開発用です。本番環境では以下のフローを推奨します：
- Authorization Code Flow（推奨）
- PKCE拡張を使用したAuthorization Code Flow（より推奨）

---

## 🎯 まとめ

**最も重要な設定**:
- **Client ID**: `test4-client`
- **Client authentication**: `OFF` （または Access Type: `public`）
- **Direct Access Grants Enabled**: `ON` ← **これが一番重要！**

この3つが正しく設定されていれば、ログインが成功するはずです。

