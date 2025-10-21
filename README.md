# Test4 - Spring Boot + Keycloak 連携アプリケーション

Keycloak認証を使用したSpring BootのWebアプリケーションです。

## 機能

- Keycloakを使用したOAuth2/OpenID Connect認証
- ログイン画面
- ユーザー情報表示画面（Username、Email、First Name、Last Name、アクセストークン）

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

- **Client ID**: `test4-client`
- **Client Protocol**: `openid-connect`
- **Access Type**: `confidential`
- **Valid Redirect URIs**: 
  - `http://localhost:8090/login/oauth2/code/keycloak`
  - `http://localhost:8090/*`
- **Web Origins**: `http://localhost:8090`

### 4. Client Secretの取得

1. 作成したクライアントの「Credentials」タブを開く
2. 「Secret」をコピー
3. `src/main/resources/application.yml` の `client-secret` に設定

```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          keycloak:
            client-secret: ここにコピーしたSecretを貼り付け
```

### 5. ユーザーの作成

テスト用のユーザーを作成してください：

1. Keycloak管理コンソールで「Users」を選択
2. 「Add user」をクリック
3. Username、Email、First Name、Last Nameを入力
4. 「Credentials」タブでパスワードを設定（Temporaryをオフにする）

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
2. 「ログイン」ボタンをクリック
3. Keycloakのログイン画面にリダイレクトされる
4. 作成したユーザーでログイン
5. ログイン成功後、ユーザー情報画面が表示される

## 技術スタック

- **Spring Boot 3.2.0**
- **Spring Security**
- **Spring OAuth2 Client**
- **Thymeleaf**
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
│   │   │               ├── config/
│   │   │               │   └── SecurityConfig.java
│   │   │               └── controller/
│   │   │                   └── HomeController.java
│   │   └── resources/
│   │       ├── application.yml
│   │       └── templates/
│   │           ├── index.html
│   │           └── userinfo.html
│   └── test/
│       └── java/
├── pom.xml
└── README.md
```

## トラブルシューティング

### Keycloakに接続できない場合

- Keycloakサーバーが起動しているか確認
- Realm名が「demo」であることを確認
- Client IDが「test4-client」であることを確認
- Client Secretが正しく設定されているか確認

### リダイレクトエラーが発生する場合

- Keycloak管理コンソールでValid Redirect URIsが正しく設定されているか確認
- `http://localhost:8090/login/oauth2/code/keycloak` が設定されているか確認

### ユーザー情報が表示されない場合

- Client Scopeに「openid」「profile」「email」が含まれているか確認
- Keycloakでユーザー情報が正しく設定されているか確認

## ライセンス

このプロジェクトはMITライセンスの下で公開されています。

