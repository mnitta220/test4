# Test4 - Spring Boot + Keycloak 連携アプリケーション（シンプル版）

KeycloakのREST APIを直接使用したSpring BootのWebアプリケーションです。

**特徴:**
- ✅ Spring SecurityやKeycloak Admin Clientを使用しない、シンプルな実装
- ✅ REST APIを直接呼び出してKeycloakと連携
- ✅ セッションベースの認証管理

## 機能

- シンプルなログイン画面（ユーザー名・パスワード入力）
- ユーザー情報表示画面（Username、Email、First Name、Last Name）
- Email更新機能
- パスワード更新機能

## 必要な環境

- Java 17以上
- Maven 3.6以上
- Keycloakサーバー（localhost:8080で稼働）

## Keycloakの設定

### 1. Keycloakサーバーの起動

Keycloakサーバーをポート8080で起動してください。

### 2. Realmの作成

- Realm名: `demo`

### 3. Clientの作成

以下の設定でクライアントを作成してください：

#### Keycloak 20以降（新しいバージョン）の場合：

1. 左メニューから「Clients」をクリック
2. 「Create client」ボタンをクリック
3. **General Settings**ページ:
   - **Client type**: `OpenID Connect`
   - **Client ID**: `test4-client`
   - 「Next」をクリック
4. **Capability config**ページ:
   - **Client authentication**: `OFF` にする
   - **Authorization**: OFF のまま
   - **Authentication flow**: 
     - ✅ Standard flow（チェック）
     - ✅ **Direct access grants**（チェック）← **重要！**
   - 「Next」をクリック
5. **Login settings**ページ:
   - そのまま「Save」をクリック

#### Keycloak 19以前（古いバージョン）の場合：

1. 左メニューから「Clients」をクリック
2. 「Create」ボタンをクリック
3. **Client ID**: `test4-client`
4. **Client Protocol**: `openid-connect`
5. 「Save」をクリック
6. **Settings**タブで以下を設定:
   - **Access Type**: `public`
   - **Standard Flow Enabled**: ON
   - **Direct Access Grants Enabled**: ON ← **重要！**
   - 「Save」をクリック

### 4. ユーザーの作成

テスト用のユーザーを作成してください：

1. Keycloak管理コンソールで「Users」を選択
2. 「Add user」をクリック
3. Username、Email、First Name、Last Nameを入力
4. 「Credentials」タブでパスワードを設定（Temporaryをオフにする）

### 5. 管理者アカウント設定

`src/main/resources/application.yml` の管理者アカウント情報を確認・更新：

```yaml
keycloak:
  server-url: http://localhost:8080
  realm: demo
  admin-username: admin  # Keycloakの管理者ユーザー名
  admin-password: password  # Keycloakの管理者パスワード
```

## ビルドと実行

### Maven依存関係のインストール

```bash
mvn clean install
```

### アプリケーションの起動

```bash
mvn spring-boot:run
```

または

```bash
java -jar target/test4-0.0.1-SNAPSHOT.jar
```

アプリケーションは `http://localhost:8090` で起動します。

## 使用方法

1. ブラウザで `http://localhost:8090` にアクセス
2. Keycloakに登録したユーザー名とパスワードを入力
3. 「ログイン」ボタンをクリック
4. ユーザー情報画面が表示される
5. Emailの編集や、パスワード更新が可能

## 技術スタック

- **Spring Boot 3.2.0**
- **Spring Web**
- **Thymeleaf**
- **RestTemplate** (Keycloak REST API呼び出し用)
- **Java 17**
- **Maven**

## プロジェクト構成

```
test4/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── example/
│   │   │           └── test4/
│   │   │               ├── Test4Application.java
│   │   │               ├── controller/
│   │   │               │   └── HomeController.java
│   │   │               └── service/
│   │   │                   └── KeycloakService.java
│   │   └── resources/
│   │       ├── application.yml
│   │       └── templates/
│   │           ├── index.html
│   │           ├── userinfo.html
│   │           └── password-update.html
│   └── test/
│       └── java/
├── pom.xml
└── README.md
```

## アーキテクチャ

### 認証フロー

1. ユーザーがユーザー名とパスワードを入力
2. Keycloakのトークンエンドポイントを呼び出してアクセストークンを取得
3. アクセストークンとログイン情報をセッションに保存
4. 以降のリクエストはセッションで認証状態を管理
5. ユーザー情報画面でアクセストークンを表示

### Keycloak連携

- **KeycloakService**: Keycloak REST APIを直接呼び出し
  - `getUserAccessToken()`: ユーザーのアクセストークンを取得（Resource Owner Password Credentials Grant）
  - `getAdminAccessToken()`: 管理者トークンを取得
  - `getUserInfo()`: ユーザー情報を取得
  - `updateUserEmail()`: Emailを更新
  - `updateUserPassword()`: パスワードを更新
  - `extractPreferredUsername()`: アクセストークン（JWT）からpreferred_usernameを抽出

### 使用API

- `POST /realms/{realm}/protocol/openid-connect/token` - ユーザーのアクセストークン取得
- `POST /realms/master/protocol/openid-connect/token` - 管理者トークン取得
- `GET /admin/realms/{realm}/users` - ユーザー検索
- `GET /admin/realms/{realm}/users/{id}` - ユーザー情報取得
- `PUT /admin/realms/{realm}/users/{id}` - ユーザー情報更新
- `PUT /admin/realms/{realm}/users/{id}/reset-password` - パスワードリセット

## 主な変更点（Spring Security版との違い）

### 削除した機能
- ❌ Spring Security
- ❌ Spring OAuth2 Client
- ❌ Keycloak Admin Client
- ❌ OAuth2/OIDC自動認証フロー

### 追加した機能
- ✅ RestTemplateを使用したREST API呼び出し
- ✅ セッションベースの認証管理
- ✅ 手動でのログイン処理
- ✅ シンプルなログインフォーム

### メリット
- より軽量な依存関係
- コードが読みやすく、デバッグしやすい
- REST APIの動作を直接理解できる
- カスタマイズが容易

### デメリット
- 本格的な認証機能（トークン検証、リフレッシュなど）は未実装
- セキュリティはSpring Securityほど堅牢ではない

## セキュリティについて

**注意:** この実装は学習・開発用です。本番環境では以下の対策が必要です：

- パスワードの暗号化送信
- CSRF保護
- XSS対策
- トークンの適切な管理
- セッションのセキュリティ強化

## トラブルシューティング

### Keycloakに接続できない場合

- Keycloakサーバーが起動しているか確認
- Realm名が「demo」であることを確認
- 管理者アカウント情報が正しいか確認

### ユーザー情報が表示されない場合

- Keycloakでユーザーが正しく作成されているか確認
- ユーザー情報（Email、First Name、Last Name）が設定されているか確認

### Email/パスワード更新に失敗する場合

- 管理者アカウントが正しいか確認
- master realmの管理者が、demo realmを管理する権限を持っているか確認

### アクセストークンが表示されない、またはログインに失敗する場合

- **Direct Access Grants Enabled**が有効になっているか確認
  - Keycloak管理コンソールで`test4-client`の設定を確認
  - Capability configで「Direct access grants」にチェックが入っているか確認
- Client IDが`test4-client`であることを確認
- ユーザー名とパスワードが正しいか確認
- コンソールにエラーメッセージが表示されていないか確認

## ライセンス

このプロジェクトはMITライセンスの下で公開されています。
