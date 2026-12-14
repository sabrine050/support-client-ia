# Assistant de support client avec IA

Mini-projet **Java avancé** (Pr Hanae SBAI), sujet n°28 : *Assistant de support client avec IA*.
Technologies : **Jakarta EE** (Servlets, JSP, JPA, EJB, CDI, WebSocket), **WildFly**, **MySQL**, **Java 17+**,
appel d'une API d'IA avec `java.net.http`.

| | |
|---|---|
| Binôme | **[NOM Prénom - Étudiant 1]** et **[NOM Prénom - Étudiant 2]** |
| Groupe | **[G10 / G12 / G6]** |
| Dépôt | `https://github.com/[compte]/support-client-ia` |
| Rendu du code | 14 décembre 2026 |

---

## 1. Présentation

Un **client** ouvre une conversation et pose ses questions à un **chatbot IA**. Le bot répond uniquement à partir
des **articles d'aide publiés** et affiche les articles utilisés comme **sources**.
Si le bot ne sait pas répondre (aucun article trouvé, ou API d'IA en panne) deux fois de suite, ou si le client le
demande, la conversation est **transférée à un agent humain** qui répond **en direct** grâce à un WebSocket.
L'**administrateur** gère les articles, les mots-clés, les catégories et les utilisateurs, et suit les statistiques
dans un tableau de bord.

### Cycle de vie d'une conversation

```
BOT ──(2 échecs consécutifs du bot, ou bouton « Parler à un agent »)──> EN_ATTENTE
EN_ATTENTE ──(un agent la prend en charge)──> PRISE_EN_CHARGE
PRISE_EN_CHARGE ──(l'agent la clôture)──> CLOSE ──> le client peut la noter (1 à 5)
```

### Rôles

| Rôle | Ce qu'il peut faire |
|---|---|
| **CLIENT** | Créer des conversations, discuter avec le bot, voir les sources, demander un agent, recevoir les réponses en temps réel, noter une conversation terminée |
| **AGENT** | Voir la file d'attente, prendre en charge une conversation, répondre en direct, clôturer |
| **ADMIN** | CRUD des articles, mots-clés, catégories et utilisateurs, tableau de bord |

### Règles de gestion

- Le bot n'utilise que les **articles publiés** (les brouillons sont ignorés).
- **Escalade automatique** après **2 échecs consécutifs** (aucun article trouvé ou API en panne) ; le compteur est remis à zéro après une réponse réussie.
- **Transfert manuel** possible tant que le statut est `BOT`.
- **Prise en charge exclusive** par un seul agent : verrou optimiste (`@Version` sur `Conversation`).
- Le bot **se tait** dès que le statut n'est plus `BOT`.
- Un client ne voit **que ses conversations** ; une conversation `CLOSE` n'accepte plus de messages.
- **Note de satisfaction** de 1 à 5, une seule fois, uniquement après la clôture.
- Un mot-clé utilisé par un article ne peut pas être supprimé ; son libellé est unique sans tenir compte de la casse.
- Une catégorie utilisée par des articles ne peut pas être supprimée.
- **Email unique** ; un **compte désactivé** ne peut plus se connecter (contrôlé à chaque requête).

---

## 2. Architecture

Chaque couche n'appelle que celle du dessous.

```
Navigateur (JSP, JavaScript, WebSocket)
      ↓
Présentation : web (servlets), websocket (endpoint), security (filtre)
      ↓
Services : règles métier et transactions
      ↓
Repositories (JPA)                 AiClient (appel à l'IA)
      ↓                                   ↓
   MySQL                              API d'IA
```

| Package `com.supportia` | Rôle |
|---|---|
| `model` | Entités JPA (`Utilisateur`, `Article`, `Conversation`, `Message`...) et enums |
| `repository` | Accès à la base (EJB `@Stateless`, requêtes JPQL paramétrées) |
| `service` | Règles métier, transactions, classes « pures » testables (`DecisionBot`, `EscaladePolicy`...) |
| `ai` | Interface `AiClient`, `MockAiClient` (simulé), `RealAiClient` (`java.net.http`) |
| `web` | Servlets (une servlet n'appelle jamais un repository) |
| `websocket` | Endpoint WebSocket et diffusion des événements |
| `security` | Hachage BCrypt, session, filtre de contrôle d'accès |

Les pages JSP sont dans `src/main/webapp/WEB-INF/views` (inaccessibles directement depuis le navigateur).

**Choix de conception**
- `BusinessException` (non vérifiée, `@ApplicationException(rollback = true)`) : une règle violée annule la transaction.
- `AiException` (vérifiée) : n'annule pas la transaction, ce qui permet d'enregistrer l'échec du bot et de compter l'escalade.
- Les services publient des **événements CDI** (`EvenementConversation`) ; le WebSocket les reçoit **après le commit** : un message n'est jamais diffusé si la transaction échoue.
- L'IA est derrière une interface : on bascule entre mode simulé et mode réel sans toucher au `ChatbotService`.

Les diagrammes (cas d'utilisation, classes, séquences A/B/C, architecture) sont dans le dossier [`Docs/`](Docs/).

### Modèle de données

```
utilisateur (id, nom, email unique, mot_de_passe_hash, role, actif, date_creation)
categorie (id, nom unique, description)
article (id, titre, contenu, publie, date_creation, categorie_id, auteur_id)
mot_cle (id, libelle unique)
article_mot_cle (article_id, mot_cle_id)
conversation (id, client_id, agent_id, statut, echecs_consecutifs, date_debut, date_fin, satisfaction, version)
message (id, conversation_id, expediteur, contenu, date_envoi)
message_source (message_id, article_id)      -- articles cités par une réponse du bot
```

Il n'y a pas de table « ticket » : une conversation `EN_ATTENTE` est la demande à traiter.
Script de création : [`sql/schema.sql`](sql/schema.sql).

---

## 3. Prérequis

| Outil | Version testée |
|---|---|
| JDK | 17 ou plus (testé avec 23) |
| Maven | 3.8 ou plus |
| WildFly | 42 (Jakarta EE 10), en mode standalone |
| MySQL | 8.0 (testé avec 8.0.36) + MySQL Workbench |
| Pilote JDBC | `mysql-connector-j-26.10.0.jar` |
| IDE (facultatif) | IntelliJ IDEA Ultimate |

---

## 4. Installation

### 4.1 Récupérer le code

```powershell
git clone https://github.com/[compte]/support-client-ia.git
cd support-client-ia
mvn clean package
```
`BUILD SUCCESS` est attendu (les tests JUnit sont exécutés).

### 4.2 Base de données (MySQL Workbench)

1. Ouvrir `sql/schema.sql` (*File > Open SQL Script*) et l'exécuter (éclair).
   **Attention : ce script supprime puis recrée les tables de l'application.**
2. Ouvrir `sql/donnees-demo.sql` et l'exécuter. Le dernier `SELECT` doit afficher :

| table | lignes |
|---|---|
| utilisateur | 7 |
| categorie | 5 |
| mot_cle | 20 |
| article | 20 |
| article_mot_cle | 40 |
| conversation | 16 |
| message | 80 |
| message_source | 25 |

### 4.3 Pilote MySQL et datasource (WildFly)

1. Copier `mysql-connector-j-26.10.0.jar` dans `[WILDFLY]\standalone\deployments`.
2. Démarrer WildFly, puis, dans **PowerShell**, ouvrir la console d'administration :
```powershell
& C:\wildfly\bin\jboss-cli.bat --connect
```
3. Dans la **console jboss-cli** (et pas dans PowerShell), créer la datasource :
```
data-source add --name=SupportDS --jndi-name=java:/jdbc/SupportDS --driver-name=mysql-connector-j-26.10.0.jar --connection-url=jdbc:mysql://localhost:3306/support_client_ia --user-name=root --password=VOTRE_MOT_DE_PASSE
/subsystem=datasources/data-source=SupportDS:test-connection-in-pool
```
Le test doit répondre `"outcome" => "success"`. Le mot de passe MySQL n'est enregistré **que** dans la configuration de WildFly : il ne doit jamais figurer dans Git.

Conventions communes : base `support_client_ia`, datasource JNDI `java:/jdbc/SupportDS`, unité de persistance `supportPU`.

### 4.4 Déployer et lancer

**Avec IntelliJ** : *Run > Edit Configurations > JBoss/WildFly Server > Local*, serveur `C:\wildfly`, artifact
`support-client-ia:war exploded`, puis **Run**. L'URL de contexte est fixée par `WEB-INF/jboss-web.xml`.

**Sans IntelliJ** : copier `target/support-client-ia.war` dans `[WILDFLY]\standalone\deployments` pendant que WildFly tourne.

Ouvrir ensuite : **http://localhost:8080/support-client-ia/**

> `persistence.xml` : `hibernate.hbm2ddl.auto` doit valoir **`none`** pour le rendu (les tables viennent de `sql/schema.sql`).
> Pendant le développement, `update` laisse Hibernate compléter le schéma.

---

## 5. Configuration de l'IA

Par défaut, l'application utilise le **mode simulé** (`MockAiClient`) : aucune clé ni connexion Internet n'est nécessaire.
C'est aussi le **plan B de la démonstration** si le réseau tombe.

Pour utiliser une vraie API d'IA, définir ces valeurs **avant le démarrage de WildFly** (jamais dans le code ni dans Git) :

| Variable d'environnement | Option VM équivalente | Rôle | Défaut |
|---|---|---|---|
| `AI_MODE` | `-Dai.mode=reel` | `reel` pour l'API, sinon mode simulé | simulé |
| `AI_API_KEY` | `-Dai.api.key=...` | clé de l'API (obligatoire en mode réel) | - |
| `AI_MODEL` | `-Dai.model=...` | modèle utilisé | `claude-haiku-5-5` |
| `AI_TIMEOUT_SECONDS` | `-Dai.timeout.seconds=...` | délai maximal d'un appel | `15` |

Dans IntelliJ, la configuration WildFly n'a pas de champ « variables d'environnement » : utiliser **VM options**.
Ce champ **remplace** les réglages par défaut de WildFly ; il faut donc les y remettre :
```
-Xms64M -Xmx512M -Djava.net.preferIPv4Stack=true -Djava.awt.headless=true -Djboss.modules.system.pkgs=org.jboss.byteman -Dai.mode=reel -Dai.api.key=VOTRE_CLE
```
Un changement d'options exige **Stop puis Run** (un simple Redeploy ne suffit pas).

**Tester la panne de l'API** : avec `-Dai.mode=reel -Dai.api.key=cle-invalide`, chaque appel échoue (erreur 401) ;
après deux questions qui trouvent des articles, la conversation passe en `EN_ATTENTE`.

---

## 6. Comptes de test

Ces comptes sont créés par `sql/donnees-demo.sql` (mots de passe de **démonstration** uniquement, stockés hachés en BCrypt).

| Email | Mot de passe | Rôle | Page d'accueil |
|---|---|---|---|
| `admin@support.test` | `Admin2026!` | ADMIN | `/admin/articles` |
| `agent@support.test` | `Agent2026!` | AGENT (Agent Démo) | `/agent/conversations` |
| `agent2@support.test` | `Agent2026!` | AGENT (Karim Benali) | `/agent/conversations` |
| `client@support.test` | `Client2026!` | CLIENT (Client Démo) | `/client/conversations` |
| `salma@client.test`, `youssef@client.test`, `nadia@client.test` | `Client2026!` | CLIENT | `/client/conversations` |

Un nouveau compte peut aussi être créé par `/inscription` (toujours avec le rôle CLIENT).

---

## 7. Parcours de démonstration

Utiliser **deux navigateurs** (ou une fenêtre de navigation privée) : un pour le client, un pour l'agent.

**A. Le bot répond, avec ses sources**
1. Se connecter en `client@support.test`, cliquer sur **Nouvelle conversation**.
2. Poser : `Comment suivre ma livraison ?` → réponse du bot et ligne **Sources**.
3. Autres questions qui fonctionnent : `Quels sont les moyens de paiement ?`, `J'ai oublié mon mot de passe`,
   `Comment annuler ma commande ?`, `Quelle est la garantie ?`.

**B. Le bot échoue et escalade**
1. Dans une nouvelle conversation, poser `recette de pizza` : le bot demande de reformuler (échec 1).
2. Poser une seconde question sans réponse (`Mon casque grésille`) : la conversation passe en **« en attente d'un agent »**.
3. Variante : le bouton **Parler à un agent** transfère immédiatement.

**C. L'agent prend le relais, en direct**
1. Se connecter en `agent@support.test` : la conversation est dans la **file d'attente**. Cliquer sur **Prendre en charge**.
2. Côté client, le bandeau passe en vert **sans recharger la page**.
3. L'agent écrit : le message apparaît instantanément chez le client (WebSocket), et inversement.
4. L'agent clique sur **Clôturer** : le client voit le formulaire de **notation** (1 à 5).

**D. Administration** : en `admin@support.test`, gérer articles (publié ou brouillon), mots-clés, catégories, utilisateurs,
puis ouvrir le **tableau de bord**.

### Chiffres attendus du tableau de bord avec les données de démo

| Section 1 : assistant | Valeur |
|---|---|
| Taux de résolution par le bot | 43,8 % (7 conversations sur 16) |
| Questions sans réponse | 5 (« recette de pizza » : 3 fois) |
| Volume par catégorie | Livraison 4, Paiement 4, Retours 3, Compte 2, Produits 1 |

| Section 2 : agents | Valeur |
|---|---|
| En attente / en cours / clôturées | 2 / 1 / 4 |
| Agent Démo | 3 prises en charge, 2 clôturées, note moyenne 4,0 |
| Karim Benali | 2 prises en charge, 2 clôturées, note moyenne 4,0 |

---

## 8. Routes

| Route | Méthode | Accès | Rôle de la route |
|---|---|---|---|
| `/login`, `/inscription` | GET, POST | public | Connexion, inscription |
| `/deconnexion` | POST | connecté | Déconnexion |
| `/admin/articles` | GET, POST | ADMIN | CRUD des articles |
| `/admin/mots-cles` | GET, POST | ADMIN | CRUD des mots-clés |
| `/admin/categories` | GET, POST | ADMIN | CRUD des catégories |
| `/admin/utilisateurs` | GET, POST | ADMIN | CRUD des utilisateurs |
| `/admin/tableau-de-bord` | GET | ADMIN | Statistiques (assistant et agents) |
| `/client/conversations` | GET, POST | CLIENT | Mes conversations, nouvelle conversation |
| `/client/chat?id=` | GET, POST | CLIENT | Chat avec le bot, envoi d'une question |
| `/client/notation` | POST | CLIENT | Note de satisfaction |
| `/agent/conversations` | GET, POST | AGENT | File d'attente, prise en charge |
| `/agent/chat?id=` | GET, POST | AGENT | Réponse et clôture |
| `/api/conversations/{id}/transfert` | POST | CLIENT | Transfert manuel vers un agent (JSON) |
| `/ws/conversations/{id}` | WebSocket | CLIENT ou AGENT concerné | Messages et changements de statut en temps réel |

Format des messages WebSocket : `{type, id, conversationId, expediteur, contenu, statut, date}` avec `type` égal à
`MESSAGE` ou `CHANGEMENT_STATUT`.

---

## 9. Sécurité

- **Mots de passe** : BCrypt (haché, salé, irréversible) ; règle : 8 à 72 caractères avec au moins une lettre et un chiffre.
- **Contrôle d'accès par rôle** : filtre `SecurityFilter` par préfixe d'URL (`/admin`, `/agent`, `/client`), 403 si le rôle ne convient pas, 401 pour l'API sans session.
- **Propriété des données** : le service vérifie qu'une conversation appartient au client connecté (l'identité vient toujours de la **session**, jamais d'un formulaire).
- **WebSocket** : l'endpoint vérifie la session, le compte actif et l'appartenance à la conversation ; seul l'agent concerné peut écrire.
- **Compte désactivé** : déconnecté dès la requête suivante.
- **Session** : nouvel identifiant à la connexion (`changeSessionId`).
- **XSS** : tout texte affiché passe par `<c:out>` ; côté JavaScript, insertion en texte brut (`textContent`, `createTextNode`).
- **Injection SQL** : requêtes JPQL toujours paramétrées.
- **Secrets** : aucune clé ni mot de passe dans Git (clé d'IA et mot de passe MySQL en configuration locale).
- **Erreurs** : pages 403, 404 et 500 propres (`web.xml`), pile d'erreurs uniquement dans les logs.

---

## 10. Tests

```powershell
mvn clean test
```
Les tests sont dans `src/test/java` (même package que la classe testée) : **52 tests**.

| Classe de test | Ce qu'elle vérifie |
|---|---|
| `EscaladePolicyTest`, `DecisionBotTest` | Seuil de 2 échecs, remise à zéro, bot muet, transfert manuel |
| `ConversationPolicyTest` | Règles de l'espace agent (prise en charge, réponse, clôture, visibilité) |
| `NotationPolicyTest` | Note de 1 à 5, uniquement après clôture |
| `RechercheTexteTest` | Normalisation, mots vides, score des articles |
| `MockAiClientTest`, `PromptIaTest` | Client simulé, consignes envoyées à l'IA |
| `MotDePasseTest` | Règles de mot de passe, BCrypt |
| `CalculStatsTest` | Taux de résolution, regroupement des questions sans réponse |
| `ChatbotServiceTest` | Réponse avec sources, échecs, escalade, bot muet, accès, historique (faux objets, sans serveur) |

Les règles métier sont dans des classes « pures » (sans base ni serveur), ce qui les rend testables avec JUnit seul.

---

## 11. Organisation du projet

```
support-client-ia/
├── pom.xml
├── README.md
├── Docs/                       diagrammes (cas d'utilisation, classes, séquences, architecture)
├── sql/
│   ├── schema.sql              création des tables
│   └── donnees-demo.sql        données de démonstration
└── src/
    ├── main/
    │   ├── java/com/supportia/ {model, repository, service, ai, web, websocket, security}
    │   ├── resources/META-INF/persistence.xml
    │   └── webapp/             index.jsp, static/style.css, WEB-INF/{views, web.xml, jboss-web.xml}
    └── test/java/com/supportia/
```

---

## 12. Travail en équipe

Dépôt Git sur **`main`** (pas de branches ni de pull requests). Règles : `git pull` avant de coder et avant chaque push ;
petits commits avec un message explicite ; jamais de code qui ne compile pas (`mvn clean package` en `BUILD SUCCESS` avant chaque push) ;
fichiers partagés annoncés à l'autre (`pom.xml`, `persistence.xml`, `README.md`, `jboss-web.xml`, entités partagées) ;
relecture croisée après chaque gros commit.

### Répartition du travail

> **À COMPLÉTER : cette section doit refléter l'historique Git (`git shortlog -sn`).**

| Partie | Réalisé par |
|---|---|
| Conception (cas d'utilisation, classes, séquences, architecture) | [à compléter] |
| Articles, mots-clés, catégories, utilisateurs (CRUD) | [à compléter] |
| Authentification, BCrypt, filtre de sécurité, pages d'erreur | [à compléter] |
| Chatbot (`ChatbotService`, package `ai`, recherche) | [à compléter] |
| Écran client, bouton « Parler à un agent », notation | [à compléter] |
| Espace agent, WebSocket (serveur et client) | [à compléter] |
| Statistiques et tableau de bord | [à compléter] |
| Script SQL et données de démonstration | [à compléter] |
| Tests JUnit | [à compléter] |
| README, présentation, relecture croisée | [à compléter] |

---

## 13. Limites connues et pistes d'amélioration

- **Recherche** par mots entiers, sans racines (« livrer » ne trouve pas « livraison ») : d'où l'importance des mots-clés des articles. Piste : recherche plein texte MySQL ou embeddings.
- **Appel à l'IA dans la transaction** : une API lente garde une connexion ouverte pendant l'appel (limitée par le délai de 15 secondes). Piste : appel asynchrone.
- **WebSocket** : la session HTTP est récupérée à la poignée de main ; une version durcie utiliserait un jeton à usage unique.
- **Non réalisé** : export CSV des statistiques, graphiques (les chiffres sont affichés), réinitialisation de mot de passe par e-mail, pagination des listes. *(à ajuster selon l'avancement)*
- Le mode réel de l'IA a été testé en simulant une panne (clé invalide) ; la démonstration repose sur le **mode simulé**.

---

## 14. Dépannage

| Symptôme | Cause et solution |
|---|---|
| `Unknown column ...` ou `Table ... doesn't exist` | Le schéma n'est pas à jour : réexécuter `sql/schema.sql` puis `sql/donnees-demo.sql` |
| Erreur dans la console jboss-cli sur `data-source add` | Ne pas mettre de guillemets ni de `=>` autour du nom du pilote ; ces commandes se tapent dans la **console jboss-cli**, pas dans PowerShell |
| `mvn` : `package org.junit.jupiter.api does not exist` | Une classe de test est dans `src/main` : la déplacer dans `src/test/java` |
| `mvn test` affiche trop de tests | Lancer `mvn clean test` (anciens fichiers dans `target`) |
| `BusinessException` affichée en erreur 500 | L'annotation `@ApplicationException(rollback = true)` manque sur la classe |
| Les options VM n'ont aucun effet | Faire **Stop puis Run** ; vérifier qu'elles figurent dans la ligne `JAVA_OPTS` de la console |
| Après une réinitialisation SQL, comportements étranges | Se déconnecter (ou relancer WildFly) : les sessions pointent vers d'anciens identifiants |
| `git pull` ouvre l'éditeur Vim | Échap, puis `:wq`, puis Entrée ; ou utiliser `git pull --no-edit` |
| `mvn` ne trouve pas `org.mindrot` | Dans IntelliJ, cliquer sur **Load Maven Changes** |
| Tomcat à la place de WildFly | Non adapté (javax au lieu de jakarta, pas de JPA/CDI) : utiliser WildFly |
