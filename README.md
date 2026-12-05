# Support client avec IA
 
Mini-projet Java avancé n°28 : assistant de support client avec chatbot IA et transfert vers un agent humain.
 
Binôme : **[Nom Prénom 1]** (Étudiant 1) et **[Nom Prénom 2]** (Étudiant 2)
Encadrante : Pr Hanae SBAI. Groupe : [G10 / G12 / G6]
Rendu du code : **14 décembre 2026**. Soutenances au plus tard le 19 décembre 2026.
 
---
 
## 1. Le projet en une minute
 
Un client ouvre une conversation et pose des questions à un **chatbot IA**. Le chatbot répond à partir d'une base d'**articles d'aide publiés** et affiche ses sources. S'il ne sait pas répondre (aucun article trouvé, ou API en panne), ou si le client le demande, la conversation est **transférée à un agent humain** qui répond en direct (WebSocket).
 
- Rôles : `CLIENT`, `AGENT`, `ADMIN`
- Statuts d'une conversation : `BOT`, `EN_ATTENTE`, `PRISE_EN_CHARGE`, `CLOSE`
- Expéditeurs d'un message : `CLIENT`, `BOT`, `AGENT`
 
Règles de gestion principales :
 
- Le bot n'utilise que les articles **publiés**.
- **Escalade automatique** : après 2 échecs consécutifs du bot (aucun article ou API en panne), la conversation passe en `EN_ATTENTE`. Le compteur repart à zéro après une réponse réussie.
- Le client peut demander un agent tant que le statut est `BOT`. Le bot se tait dès que le statut change.
- **Prise en charge exclusive** : si deux agents prennent la même conversation, un seul réussit (verrou optimiste, champ `version`).
- Un client ne voit que ses propres conversations. Une conversation `CLOSE` n'accepte plus de messages.
- Note de satisfaction (1 à 5) seulement après la clôture.
- Un mot-clé utilisé par un article ne peut pas être supprimé. Les libellés sont uniques, sans tenir compte de la casse.
 
## 2. Technologies
 
Java 17+ (JDK 23 chez nous), Jakarta EE 10 (Servlets, JSP/JSTL, JPA/Hibernate, WebSocket, Bean Validation), WildFly, MySQL, Maven, JUnit 5, `java.net.http.HttpClient` pour l'API d'IA.
 
## 3. Avancement
 
| Fonctionnalité | État | Qui |
|---|---|---|
| Squelette Maven, `persistence.xml`, WildFly, MySQL | Fait | E1 |
| Diagrammes, architecture, maquettes, cahier des charges | Fait | E1 |
| Entités `MotCle` et `Article` | Fait | E1 |
| CRUD des mots-clés | Fait | E1 |
| CRUD des articles (recherche, mots-clés, publier ou brouillon) | Fait | E1 |
| Catégorie et auteur dans `Article` | À faire, attend `Categorie` et `Utilisateur` | E1 |
| Entités `Categorie`, `Utilisateur`, enum `Role` | **À faire en premier** | E2 |
| Connexion, BCrypt, filtre de sécurité, pages d'erreur | À faire | E2 |
| CRUD des catégories et des utilisateurs | À faire | E2 |
| Entités `Conversation` et `Message`, enums de statut | À faire ensemble | E1 + E2 |
| Client IA (`AiClient`, `MockAiClient`, `RealAiClient`) et `ChatbotService` | À faire | E1 |
| Écran client, bouton « Parler à un agent » | À faire | E1 |
| Route de transfert, espace agent, prise en charge | À faire | E2 |
| WebSocket (serveur : E2, côté client : E1) | À faire | E1 + E2 |
| Statistiques (chatbot : E1, agents : E2), export CSV | À faire | E1 + E2 |
 
## 4. Installation
 
Prérequis : JDK 17 ou plus, Maven, IntelliJ IDEA Ultimate, MySQL et Workbench, WildFly (dernière version stable Jakarta EE 10 ou plus, zip dézippé dans un chemin simple sans espaces, par exemple `C:\wildfly`, **en dehors du projet**).
 
1. **Cloner le dépôt depuis IntelliJ** : écran d'accueil, *Clone Repository*, onglet *GitHub*, choisir `support-client-ia`, *Clone*, *Trust Project*. Ne pas créer de nouveau projet avec l'assistant *New Project*.
2. **Compiler** : `mvn clean package` doit afficher `BUILD SUCCESS`. Si des imports restent rouges, cliquer sur *Load Maven Changes* (icône « m »).
3. **Créer la base** (MySQL Workbench) :
```sql
CREATE DATABASE support_client_ia CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```
4. **Pilote MySQL** : télécharger Connector/J (fichier `.jar`) et le copier dans `C:\wildfly\standalone\deployments`.
5. **Lancer WildFly une première fois** depuis IntelliJ (voir l'étape 7), puis ouvrir un **nouveau terminal PowerShell** et lancer la console WildFly :
```powershell
& C:\wildfly\bin\jboss-cli.bat --connect
```
   Le prompt devient `[standalone@localhost:9990 /]`. **Les commandes suivantes se tapent dans cette console, pas dans PowerShell.**
6. **Créer la datasource** : relever le nom exact du pilote avec `/subsystem=datasources:installed-drivers-list`, puis, sur une seule ligne et sans guillemets autour du nom :
```
data-source add --name=SupportDS --jndi-name=java:/jdbc/SupportDS --driver-name=NOM_EXACT_DU_JAR --connection-url=jdbc:mysql://localhost:3306/support_client_ia --user-name=root --password=VOTRE_MOT_DE_PASSE
```
   Tester : `/subsystem=datasources/data-source=SupportDS:test-connection-in-pool` doit afficher `"outcome" => "success"`. Puis `exit`.
7. **Configurer le lancement dans IntelliJ** : *Run > Edit Configurations > + > JBoss/WildFly Server > Local*, *Configure* pour pointer vers `C:\wildfly`, onglet *Deployment*, *+ > Artifact > `support-client-ia:war exploded`*.
   Si le champ *Application context* est introuvable, ce n'est pas bloquant : `src/main/webapp/WEB-INF/jboss-web.xml` fixe déjà le contexte `/support-client-ia`.
 
Le mot de passe MySQL reste uniquement dans la configuration de **votre** WildFly. Il ne doit jamais apparaître dans le code ni dans Git.
 
Les tables sont créées automatiquement par Hibernate au premier déploiement (`hibernate.hbm2ddl.auto=update`, en développement). Le script SQL de référence sera fourni pour le rendu.
 
## 5. Lancer et vérifier
 
Lancer la configuration WildFly avec le bouton ▶. Quand la console indique que l'application est déployée :
 
| Adresse | Contenu |
|---|---|
| `http://localhost:8080/support-client-ia/` | Page d'accueil de test |
| `http://localhost:8080/support-client-ia/admin/articles` | CRUD des articles |
| `http://localhost:8080/support-client-ia/mots-cles` | CRUD des mots-clés (sera déplacé sous `/admin/mots-cles`) |
 
Tests automatiques : `mvn test`.
 
## 6. Structure du projet
 
```
src/main/java/com/supportia/
    model/        entités JPA et énumérations
    repository/   accès aux données (EntityManager)
    service/      règles métier, BusinessException
    ai/           AiClient, MockAiClient, RealAiClient
    web/          servlets
    websocket/    endpoint du chat
    security/     filtre d'authentification
src/main/resources/META-INF/persistence.xml
src/main/webapp/WEB-INF/views/     pages JSP
src/main/webapp/WEB-INF/jboss-web.xml
src/test/java/                     tests JUnit
Docs/                              diagrammes, architecture, maquettes
```
 
## 7. Architecture et conventions de code
 
Chaque couche n'appelle que celle du dessous : **JSP, servlet, service, repository, MySQL**.
 
- Les repositories et les services sont des EJB `@Stateless`. Les repositories utilisent `@PersistenceContext(unitName = "supportPU")` : WildFly crée l'`EntityManagerFactory` et gère les transactions. On n'écrit jamais `Persistence.createEntityManagerFactory`.
- Les servlets utilisent `@EJB` pour appeler un service. Une servlet n'appelle jamais directement un repository.
- Aucune règle métier dans les servlets ni dans les JSP.
- Les erreurs attendues (doublon, accès refusé, objet introuvable) se signalent avec `BusinessException`. La servlet l'attrape et affiche le message.
- Les servlets suivent le motif **Post-Redirect-Get** : après un POST on redirige, le message de succès ou d'erreur passe par la session.
- Le texte affiché est échappé avec `<c:out>` (protection XSS). Les requêtes JPQL sont toujours paramétrées.
 
**Pour créer un nouveau CRUD, copiez le modèle des mots-clés** : `MotCle`, `MotCleRepository`, `MotCleService`, `MotCleServlet`, `mots-cles.jsp`. C'est le même enchaînement pour les catégories et les utilisateurs.
 
### Routes
 
| Préfixe | Réservé à |
|---|---|
| `/admin/...` | `ADMIN` |
| `/agent/...` | `AGENT` (et `ADMIN`) |
| `/client/...` | `CLIENT` |
| `/api/...` | selon la route (ex. `POST /api/conversations/{id}/transfert`) |
| `/login`, `/inscription` | public |
 
Le filtre de sécurité protège par préfixe : respectez ces préfixes pour toute nouvelle page.
 
### Messages WebSocket (format commun)
 
```json
{
  "type": "MESSAGE",
  "conversationId": 12,
  "expediteur": "AGENT",
  "contenu": "Bonjour, comment puis-je vous aider ?",
  "statut": "PRISE_EN_CHARGE",
  "date": "2026-12-01T14:30:00"
}
```
 
`type` vaut `MESSAGE` ou `CHANGEMENT_STATUT`.
 
## 8. Modèle de données
 
| Table | Colonnes principales |
|---|---|
| `utilisateur` | id, nom, email (unique), mot_de_passe_hash, role, actif, date_creation |
| `categorie` | id, nom (unique), description |
| `article` | id, titre, contenu, publie, date_creation, categorie_id, auteur_id |
| `mot_cle` | id, libelle (unique) |
| `article_mot_cle` | article_id, mot_cle_id |
| `conversation` | id, client_id, agent_id (nullable), statut, echecs_consecutifs, date_debut, date_fin, satisfaction, version |
| `message` | id, conversation_id, expediteur, contenu, date_envoi |
| `message_source` | message_id, article_id (articles utilisés par une réponse du bot) |
 
Il n'y a pas de table de tickets : une conversation `EN_ATTENTE` représente la demande à traiter.
 
## 9. Travailler à deux sur `main`
 
Nous travaillons **directement sur `main`**, sans autres branches ni pull requests. Règles obligatoires :
 
1. `git pull` avant de commencer à coder et avant chaque `git push`.
2. Petits commits, poussés souvent, avec un message explicite. Chacun doit avoir des commits réguliers (exigé par le sujet).
3. **Ne jamais pousser du code qui ne compile pas** : `mvn clean package` doit afficher `BUILD SUCCESS` avant chaque push.
4. Chacun travaille dans ses propres fichiers. **Annoncer à l'autre** avant de modifier un fichier partagé : `pom.xml`, `persistence.xml`, `README.md`, `jboss-web.xml`, et les entités `Utilisateur`, `Categorie`, `Conversation`, `Message`.
5. Si un push est refusé : `git pull` puis `git push`. En cas de conflit, IntelliJ ouvre l'outil de fusion à trois colonnes : garder les deux versions quand c'est possible, enregistrer, puis `git add .` et `git commit`.
6. Relire le code de l'autre après chaque gros commit : les questions de soutenance sont individuelles et portent sur tout le projet.
 
Cycle quotidien :
 
```bash
git pull
# ... coder ...
mvn clean package
git add .
git commit -m "Message explicite"
git pull
git push
```
 
## 10. Premiers pas pour Étudiant 2
 
1. Installer l'environnement (section 4) et vérifier que `/admin/articles` et `/mots-cles` s'affichent.
2. Écrire et pousser **tout de suite** `Role`, `Categorie` et `Utilisateur` (même en version minimale) : Étudiant 1 en a besoin pour compléter `Article`.
   - `Categorie` : id, nom (unique), description.
   - `Utilisateur` : id, nom, email (unique), motDePasseHash, role, actif, dateCreation.
3. Écrire ensemble `Conversation` (avec `@Version`) et `Message`, ainsi que les enums `StatutConversation` et `Expediteur`.
4. Connexion, BCrypt, session, filtre de sécurité par préfixe de route, pages d'erreur 403, 404, 500.
5. CRUD des catégories et des utilisateurs sous `/admin/...`, en copiant le modèle des mots-clés.
 
## 11. Pièges déjà rencontrés
 
- Confondre **PowerShell** et la **console WildFly** (`jboss-cli`) : les commandes `data-source add ...` ne se tapent que dans la console WildFly.
- Dans `--driver-name`, ne mettre que le nom du jar : pas de guillemets, pas de `=>`.
- Tomcat 9 est inadapté (`javax` au lieu de `jakarta`, pas de JPA ni de CDI) : on utilise WildFly.
- Git ne suit pas les dossiers vides.
- Ne pas copier WildFly dans le dossier du projet.
- Si `mvn` n'est pas reconnu dans le terminal, utiliser le panneau Maven d'IntelliJ.
 
## 12. Comptes de test
 
À compléter quand la connexion sera prête : un compte `ADMIN`, deux comptes `AGENT`, trois comptes `CLIENT` (adresses et mots de passe de démonstration).
 
## 13. Documentation
 
Le dossier `Docs/` contient les diagrammes de cas d'utilisation, de classes et de séquence (scénarios A : le bot répond, B : le bot échoue et escalade, C : l'agent prend le relais), l'architecture en couches et les maquettes. Le cahier des charges est en LaTeX (Overleaf).
 
