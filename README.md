# Grand-Hotel
Ceci est un projet de groupe

## ⚙️ Configuration de la Base de Données

Ce projet nécessite un accès à une base de données MySQL. Pour des raisons de sécurité, les identifiants de connexion ne sont pas stockés dans le code source (via Git).

**Avant de démarrer l'application, vous devez créer le fichier de configuration suivant :**

1.  Créez un fichier nommé `db.properties` dans le répertoire **`src/java`**.

2.  Ce fichier doit contenir les trois propriétés suivantes, adaptées à votre environnement local :

    | Clé de la Propriété | Description | Exemple de Valeur |
    | :--- | :--- | :--- |
    | `db.url` | L'URL complète de la connexion JDBC, incluant le fuseau horaire. | `jdbc:mysql://localhost:3306/hotel` |
    | `db.user` | Le nom d'utilisateur pour se connecter à la base de données. | `root` |
    | `db.password` | Le mot de passe associé à l'utilisateur. | `hotel-pass` |

### Exemple de `db.properties` :

```properties
db.url=jdbc:mysql://localhost:3306/nomBaseDeDonnee
db.user=root
db.password=MonMotDePasseSecret
```

**⚠️ Important :** Le fichier `db.properties` est ignoré par Git (via `.gitignore`) et ne doit pas être commité.



## 🔐 Configuration de l'Authentification Google (OAuth2)

Ce projet intègre une connexion via Google ("Se connecter avec Google"). Les identifiants secrets (Client ID et Client Secret) sont externalisés pour des raisons de sécurité.

**Pour activer la connexion Google, suivez ces étapes :**

1.  Rendez-vous sur la [Google Cloud Console](https://console.cloud.google.com/) pour récupérer vos identifiants OAuth 2.0.
2.  Créez un fichier nommé `google_oauth.properties` dans le répertoire **`src/java`**.
3.  Ajoutez les trois propriétés suivantes dans ce fichier :

| Clé de la Propriété | Description |
| :--- | :--- |
| `google.client.id` | L'identifiant client (Client ID) fourni par Google. |
| `google.client.secret` | Le code secret client (Client Secret) fourni par Google. |
| `google.redirect.uri` | L'URI de redirection autorisée (ex: `http://localhost:8085/hotel/google`). |

### Exemple de `google_oauth.properties` :

```properties
google.client.id=123456789-exemple.apps.googleusercontent.com
google.client.secret=GOCSPX-ExempleDeSecret123
google.redirect.uri=http://localhost:8085/hotel/google
```

**⚠️ Important :** Assurez-vous que l'URI de redirection correspond exactement à celle configurée dans la console Google Cloud. Ce fichier est également ignoré par Git pour protéger vos clés API.



## 🤖 Configuration de l'IA (Gemini API)

Le chatbot de l'hotel utilise l'API Google Gemini. La clé API est sécurisée dans un fichier de configuration externe.

**Pour activer le Chatbot, suivez ces étapes :**

1.  Obtenez une clé API valide sur [Google AI Studio](https://aistudio.google.com/).
2.  Créez un fichier nommé `gemini.properties` dans le répertoire **`src/java`**.
3.  Ajoutez les propriétés suivantes :

| Clé de la Propriété | Description |
| :--- | :--- |
| `gemini.api.key` | Votre clé API Google Gemini. |
| `gemini.api.url` | L'URL du modèle (ex: `https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent`). |

### Exemple de `gemini.properties` :

```properties
gemini.api.key=AIzaSy...VotreCleAPI
gemini.api.url=https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent
```

**⚠️ Important :** Ce fichier est ignoré par Git. Ne le partagez jamais publiquement.


## 💳 Configuration du Paiement (MonCash)

Ce projet intègre le service de paiement mobile MonCash. Les identifiants d'API (Client ID et Secret) sont sensibles et doivent être configurés localement.

**Pour activer les paiements MonCash, suivez ces étapes :**

1.  Assurez-vous d'avoir vos identifiants developpeur MonCash.
2.  Créez un fichier nommé `moncash.properties` dans le répertoire **`src/java`**.
3.  Ajoutez les trois propriétés suivantes dans ce fichier :

| Clé de la Propriété | Description |
| :--- | :--- |
| `moncash.client_id` | L'identifiant client (Client ID) fourni par MonCash. |
| `moncash.client_secret` | Le code secret client (Client Secret) fourni par MonCash. |
| `moncash.base_url` | L'URL de l'API. |

### Exemple de `moncash.properties` (Sandbox) :

```properties
moncash.client_id=VotreClientIdMonCash
moncash.client_secret=VotreClientSecretMonCash
moncash.base_url=[https://sandbox.moncashbutton.digicelgroup.com/Api](https://sandbox.moncashbutton.digicelgroup.com/Api)