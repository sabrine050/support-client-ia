-- =====================================================================
-- Support client IA : données de démonstration
-- A exécuter APRÈS schema.sql, dans MySQL Workbench (même base).
-- Rejouable : le script vide d'abord les tables de l'application.
--
-- Comptes de test (mots de passe de DÉMO uniquement, stockés hachés en BCrypt) :
--   admin@support.test    Admin2026!    ADMIN
--   agent@support.test    Agent2026!    AGENT  (Agent Démo)
--   agent2@support.test   Agent2026!    AGENT  (Karim Benali)
--   client@support.test   Client2026!   CLIENT (Client Démo)
--   salma@client.test, youssef@client.test, nadia@client.test   Client2026!   CLIENT
-- =====================================================================

USE support_client_ia;
SET NAMES utf8mb4;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE message_source;
TRUNCATE TABLE message;
TRUNCATE TABLE conversation;
TRUNCATE TABLE article_mot_cle;
TRUNCATE TABLE article;
TRUNCATE TABLE mot_cle;
TRUNCATE TABLE categorie;
TRUNCATE TABLE utilisateur;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------- Utilisateurs ----------
INSERT INTO utilisateur (id, nom, email, mot_de_passe_hash, role, actif, date_creation) VALUES
  (1, 'Administrateur', 'admin@support.test', '$2a$10$go05ayQEWfFrDjoCHMzCCOVr..4swu242U4gP3.1i09zuN8.bkCiu', 'ADMIN', 1, DATE_SUB(NOW(), INTERVAL 60 DAY)),
  (2, 'Agent Démo', 'agent@support.test', '$2a$10$DLe5BibpTMC0n4Wkl5Tkt.OlVOWIOSEpl24vzBygvnia48B1nj/.i', 'AGENT', 1, DATE_SUB(NOW(), INTERVAL 60 DAY)),
  (3, 'Client Démo', 'client@support.test', '$2a$10$BrkvFahoc4pcyzZe4pSA9.HDk674OCsUdW4l0oebcJm4P1Wb/MW6q', 'CLIENT', 1, DATE_SUB(NOW(), INTERVAL 60 DAY)),
  (4, 'Karim Benali', 'agent2@support.test', '$2a$10$lhBrk08jlb1dMP1M5v5yI.Mn0QBXfnu/AJUJ3xadMtfLEavF4j6dG', 'AGENT', 1, DATE_SUB(NOW(), INTERVAL 45 DAY)),
  (5, 'Salma El Amrani', 'salma@client.test', '$2a$10$DNdCbGkNNbWawVgaCBtL6OLwO3V0o6tWEvjCOqBld.59zFvOBC4yS', 'CLIENT', 1, DATE_SUB(NOW(), INTERVAL 30 DAY)),
  (6, 'Youssef Idrissi', 'youssef@client.test', '$2a$10$cGgeBL.9pjWS0ktAIHFSYOq7ZsnlX2HB8FOXaU8XXDsiJQbpckAnS', 'CLIENT', 1, DATE_SUB(NOW(), INTERVAL 21 DAY)),
  (7, 'Nadia Tazi', 'nadia@client.test', '$2a$10$WoU2v58K/iYwFV1vGIBmheinP2OhrG0CKl7oxgBUBVXxuf9MNMcaa', 'CLIENT', 1, DATE_SUB(NOW(), INTERVAL 14 DAY));

-- ---------- Catégories ----------
INSERT INTO categorie (id, nom, description) VALUES
  (1, 'Livraison', 'Suivi, délais et frais de livraison'),
  (2, 'Paiement', 'Moyens de paiement, factures et codes promo'),
  (3, 'Compte', 'Création, connexion et gestion du compte'),
  (4, 'Retours', 'Retours, remboursements et annulations'),
  (5, 'Produits', 'Garantie et disponibilité des produits');

-- ---------- Mots-clés ----------
INSERT INTO mot_cle (id, libelle) VALUES
  (1, 'livraison'),
  (2, 'suivi'),
  (3, 'colis'),
  (4, 'délai'),
  (5, 'frais de port'),
  (6, 'adresse'),
  (7, 'paiement'),
  (8, 'carte bancaire'),
  (9, 'facture'),
  (10, 'promotion'),
  (11, 'compte'),
  (12, 'inscription'),
  (13, 'mot de passe'),
  (14, 'retour'),
  (15, 'remboursement'),
  (16, 'annulation'),
  (17, 'garantie'),
  (18, 'stock'),
  (19, 'échange'),
  (20, 'fidélité');

-- ---------- Articles (18 publiés, 2 brouillons) ----------
INSERT INTO article (id, titre, contenu, publie, date_creation, categorie_id, auteur_id) VALUES
  (1, 'Suivre ma commande et ma livraison', 'Pour suivre votre colis, connectez-vous à votre compte, ouvrez « Mes commandes » puis cliquez sur « Suivre la livraison ». Un numéro de suivi vous est envoyé par e-mail dès l''expédition. Le statut est mis à jour plusieurs fois par jour.', 1, DATE_SUB(NOW(), INTERVAL 40 DAY), 1, 1),
  (2, 'Délais de livraison', 'La livraison standard prend 3 à 5 jours ouvrés. La livraison express arrive en 24 à 48 heures pour toute commande passée avant 14 h. Les délais peuvent être allongés lors des périodes de forte activité.', 1, DATE_SUB(NOW(), INTERVAL 40 DAY), 1, 1),
  (3, 'Frais de port et livraison gratuite', 'Les frais de port sont de 4,90 € en livraison standard et de 9,90 € en livraison express. La livraison standard est offerte dès 49 € d''achat.', 1, DATE_SUB(NOW(), INTERVAL 38 DAY), 1, 1),
  (4, 'Modifier mon adresse de livraison', 'Tant que la commande n''est pas expédiée, vous pouvez modifier l''adresse depuis « Mes commandes ». Une fois le colis expédié, contactez le transporteur en indiquant votre numéro de suivi.', 1, DATE_SUB(NOW(), INTERVAL 38 DAY), 1, 1),
  (5, 'Mon colis est en retard ou perdu', 'Si votre colis n''est pas arrivé 7 jours après la date prévue, contactez le support avec votre numéro de commande. Nous ouvrons une enquête auprès du transporteur, puis nous vous renvoyons un colis ou nous vous remboursons sous 5 jours ouvrés.', 1, DATE_SUB(NOW(), INTERVAL 36 DAY), 1, 1),
  (6, 'Moyens de paiement acceptés', 'Nous acceptons Visa, Mastercard, PayPal et le virement bancaire. Le paiement par carte est sécurisé par l''authentification 3D Secure. Vos données bancaires ne sont jamais enregistrées sur nos serveurs.', 1, DATE_SUB(NOW(), INTERVAL 35 DAY), 2, 1),
  (7, 'Télécharger ma facture', 'Vos factures sont disponibles dans « Mes commandes », avec le bouton « Télécharger la facture » au format PDF. Pour une facture au nom d''une entreprise, renseignez la société avant de valider la commande.', 1, DATE_SUB(NOW(), INTERVAL 35 DAY), 2, 1),
  (8, 'Mon paiement a été refusé', 'Vérifiez le numéro de carte, la date d''expiration et le plafond de paiement. Certaines banques demandent une validation dans leur application mobile. Essayez un autre moyen de paiement ou contactez votre banque.', 1, DATE_SUB(NOW(), INTERVAL 33 DAY), 2, 1),
  (9, 'Utiliser un code promotionnel', 'Saisissez votre code dans le champ « Code promo » à l''étape du panier. Un seul code est utilisable par commande et il ne se cumule pas avec les soldes.', 1, DATE_SUB(NOW(), INTERVAL 30 DAY), 2, 1),
  (10, 'Créer mon compte', 'Cliquez sur « S''inscrire », renseignez votre nom, votre adresse e-mail et un mot de passe d''au moins 8 caractères avec une lettre et un chiffre. Votre compte est actif immédiatement.', 1, DATE_SUB(NOW(), INTERVAL 30 DAY), 3, 1),
  (11, 'Mot de passe oublié', 'Sur la page de connexion, cliquez sur « Mot de passe oublié » et saisissez votre e-mail. Vous recevez un lien valable une heure pour choisir un nouveau mot de passe.', 1, DATE_SUB(NOW(), INTERVAL 28 DAY), 3, 1),
  (12, 'Modifier mes informations personnelles', 'Dans « Mon compte », section « Informations personnelles », vous pouvez changer votre nom, votre e-mail et vos adresses. Un changement d''e-mail demande une confirmation.', 1, DATE_SUB(NOW(), INTERVAL 28 DAY), 3, 1),
  (13, 'Supprimer mon compte', 'Pour supprimer votre compte, contactez le support depuis votre espace client. La suppression est définitive et efface votre historique de commandes sous 30 jours.', 1, DATE_SUB(NOW(), INTERVAL 25 DAY), 3, 1),
  (14, 'Retourner un produit', 'Vous avez 30 jours après la réception pour retourner un article non utilisé, dans son emballage d''origine. Demandez une étiquette de retour depuis « Mes commandes ». Les frais de retour sont offerts.', 1, DATE_SUB(NOW(), INTERVAL 25 DAY), 4, 1),
  (15, 'Délai de remboursement', 'Le remboursement est effectué sous 5 à 10 jours ouvrés après la réception de votre retour, sur le moyen de paiement utilisé pour la commande. Vous recevez un e-mail de confirmation.', 1, DATE_SUB(NOW(), INTERVAL 22 DAY), 4, 1),
  (16, 'Annuler ma commande', 'Vous pouvez annuler une commande tant qu''elle n''est pas expédiée, depuis « Mes commandes » avec le bouton « Annuler ». Le remboursement est alors automatique. Si la commande est déjà expédiée, utilisez la procédure de retour.', 1, DATE_SUB(NOW(), INTERVAL 22 DAY), 4, 1),
  (17, 'Garantie légale et commerciale', 'Tous nos produits bénéficient de la garantie légale de conformité de 2 ans. Certains appareils électroniques ont une garantie commerciale de 3 ans. Conservez votre facture : elle sert de preuve d''achat.', 1, DATE_SUB(NOW(), INTERVAL 20 DAY), 5, 1),
  (18, 'Produit en rupture de stock', 'Si un produit est en rupture, cliquez sur « Me prévenir » : vous recevez un e-mail dès son retour en stock. Le réassort prend en général deux à trois semaines.', 1, DATE_SUB(NOW(), INTERVAL 20 DAY), 5, 1),
  (19, 'Programme de fidélité', 'Brouillon : le programme de fidélité sera lancé au printemps. Chaque achat donnera des points échangeables contre des remises. Règles et barème à confirmer avant publication.', 0, DATE_SUB(NOW(), INTERVAL 5 DAY), 5, 1),
  (20, 'Échanger un article', 'Brouillon : pour échanger une taille ou une couleur, effectuez un retour puis passez une nouvelle commande. Procédure à valider avec l''équipe logistique avant publication.', 0, DATE_SUB(NOW(), INTERVAL 3 DAY), 4, 1);

-- ---------- Mots-clés des articles ----------
INSERT INTO article_mot_cle (article_id, mot_cle_id) VALUES
  (1, 1),
  (1, 2),
  (1, 3),
  (2, 1),
  (2, 4),
  (3, 1),
  (3, 5),
  (4, 6),
  (4, 1),
  (5, 3),
  (5, 4),
  (5, 2),
  (6, 7),
  (6, 8),
  (7, 9),
  (7, 7),
  (8, 7),
  (8, 8),
  (9, 10),
  (9, 7),
  (10, 11),
  (10, 12),
  (10, 13),
  (11, 13),
  (11, 11),
  (12, 11),
  (12, 6),
  (13, 11),
  (14, 14),
  (14, 15),
  (15, 15),
  (15, 4),
  (16, 16),
  (16, 15),
  (17, 17),
  (18, 18),
  (19, 20),
  (19, 10),
  (20, 19),
  (20, 14);

-- ---------- Conversations (tous les statuts) ----------
SET @c1 = DATE_SUB(NOW(), INTERVAL 50 HOUR);
SET @c2 = DATE_SUB(NOW(), INTERVAL 70 HOUR);
SET @c3 = DATE_SUB(NOW(), INTERVAL 20 HOUR);
SET @c4 = DATE_SUB(NOW(), INTERVAL 6 HOUR);
SET @c5 = DATE_SUB(NOW(), INTERVAL 3 HOUR);
SET @c6 = DATE_SUB(NOW(), INTERVAL 2 HOUR);
SET @c7 = DATE_SUB(NOW(), INTERVAL 100 HOUR);
SET @c8 = DATE_SUB(NOW(), INTERVAL 90 HOUR);
SET @c9 = DATE_SUB(NOW(), INTERVAL 80 HOUR);
SET @c10 = DATE_SUB(NOW(), INTERVAL 110 HOUR);
SET @c11 = DATE_SUB(NOW(), INTERVAL 30 HOUR);
SET @c12 = DATE_SUB(NOW(), INTERVAL 26 HOUR);
SET @c13 = DATE_SUB(NOW(), INTERVAL 15 HOUR);
SET @c14 = DATE_SUB(NOW(), INTERVAL 12 HOUR);
SET @c15 = DATE_SUB(NOW(), INTERVAL 8 HOUR);
SET @c16 = DATE_SUB(NOW(), INTERVAL 4 HOUR);
INSERT INTO conversation (id, client_id, agent_id, statut, echecs_consecutifs, date_debut, date_fin, satisfaction, version) VALUES
  (1, 3, NULL, 'BOT', 0, @c1, NULL, NULL, 0),
  (2, 5, NULL, 'BOT', 0, @c2, NULL, NULL, 0),
  (3, 6, NULL, 'BOT', 1, @c3, NULL, NULL, 1),
  (4, 7, NULL, 'EN_ATTENTE', 2, @c4, NULL, NULL, 2),
  (5, 3, NULL, 'EN_ATTENTE', 0, @c5, NULL, NULL, 1),
  (6, 5, 2, 'PRISE_EN_CHARGE', 0, @c6, NULL, NULL, 2),
  (7, 6, 2, 'CLOSE', 0, @c7, DATE_ADD(@c7, INTERVAL 18 MINUTE), 5, 3),
  (8, 7, 4, 'CLOSE', 0, @c8, DATE_ADD(@c8, INTERVAL 16 MINUTE), 4, 3),
  (9, 3, 4, 'CLOSE', 0, @c9, DATE_ADD(@c9, INTERVAL 14 MINUTE), NULL, 3),
  (10, 6, 2, 'CLOSE', 0, @c10, DATE_ADD(@c10, INTERVAL 16 MINUTE), 3, 3),
  (11, 5, NULL, 'BOT', 0, @c11, NULL, NULL, 0),
  (12, 7, NULL, 'BOT', 0, @c12, NULL, NULL, 0),
  (13, 6, NULL, 'BOT', 0, @c13, NULL, NULL, 0),
  (14, 3, NULL, 'BOT', 0, @c14, NULL, NULL, 0),
  (15, 5, NULL, 'BOT', 0, @c15, NULL, NULL, 0),
  (16, 7, NULL, 'BOT', 1, @c16, NULL, NULL, 1);

-- ---------- Messages ----------
INSERT INTO message (id, conversation_id, expediteur, contenu, date_envoi) VALUES
  (1, 1, 'BOT', 'Bonjour ! Posez-moi votre question, je cherche la réponse dans nos articles d''aide.', DATE_ADD(@c1, INTERVAL 1 MINUTE)),
  (2, 1, 'CLIENT', 'Comment suivre ma livraison ?', DATE_ADD(@c1, INTERVAL 3 MINUTE)),
  (3, 1, 'BOT', '(Réponse simulée) D''après l''article « Suivre ma commande et ma livraison » : Pour suivre votre colis, connectez-vous à votre compte, ouvrez « Mes commandes » puis cliquez sur « Suivre la livraison ». Un numéro de suivi vous est envoyé par e-mail dès l''expédition. Le statut est mis à jour plusieurs fois par jour.', DATE_ADD(@c1, INTERVAL 4 MINUTE)),
  (4, 2, 'BOT', 'Bonjour ! Posez-moi votre question, je cherche la réponse dans nos articles d''aide.', DATE_ADD(@c2, INTERVAL 1 MINUTE)),
  (5, 2, 'CLIENT', 'Quels sont les moyens de paiement acceptés ?', DATE_ADD(@c2, INTERVAL 3 MINUTE)),
  (6, 2, 'BOT', '(Réponse simulée) D''après l''article « Moyens de paiement acceptés » : Nous acceptons Visa, Mastercard, PayPal et le virement bancaire. Le paiement par carte est sécurisé par l''authentification 3D Secure. Vos données bancaires ne sont jamais enregistrées sur nos serveurs.', DATE_ADD(@c2, INTERVAL 4 MINUTE)),
  (7, 2, 'CLIENT', 'Comment télécharger ma facture ?', DATE_ADD(@c2, INTERVAL 6 MINUTE)),
  (8, 2, 'BOT', '(Réponse simulée) D''après l''article « Télécharger ma facture » : Vos factures sont disponibles dans « Mes commandes », avec le bouton « Télécharger la facture » au format PDF. Pour une facture au nom d''une entreprise, renseignez la société avant de valider la commande.', DATE_ADD(@c2, INTERVAL 7 MINUTE)),
  (9, 3, 'BOT', 'Bonjour ! Posez-moi votre question, je cherche la réponse dans nos articles d''aide.', DATE_ADD(@c3, INTERVAL 1 MINUTE)),
  (10, 3, 'CLIENT', 'recette de pizza', DATE_ADD(@c3, INTERVAL 3 MINUTE)),
  (11, 3, 'BOT', 'Je n''ai pas trouvé de réponse dans nos articles d''aide. Pouvez-vous reformuler votre question ? Vous pouvez aussi demander à parler à un agent.', DATE_ADD(@c3, INTERVAL 4 MINUTE)),
  (12, 4, 'BOT', 'Bonjour ! Posez-moi votre question, je cherche la réponse dans nos articles d''aide.', DATE_ADD(@c4, INTERVAL 1 MINUTE)),
  (13, 4, 'CLIENT', 'Mon casque a un grésillement quand je l''allume', DATE_ADD(@c4, INTERVAL 3 MINUTE)),
  (14, 4, 'BOT', 'Je n''ai pas trouvé de réponse dans nos articles d''aide. Pouvez-vous reformuler votre question ? Vous pouvez aussi demander à parler à un agent.', DATE_ADD(@c4, INTERVAL 4 MINUTE)),
  (15, 4, 'CLIENT', 'grésillement casque bluetooth', DATE_ADD(@c4, INTERVAL 6 MINUTE)),
  (16, 4, 'BOT', 'Je n''arrive toujours pas à vous répondre. Je transfère votre conversation à un agent, qui vous répondra dès que possible.', DATE_ADD(@c4, INTERVAL 7 MINUTE)),
  (17, 5, 'BOT', 'Bonjour ! Posez-moi votre question, je cherche la réponse dans nos articles d''aide.', DATE_ADD(@c5, INTERVAL 1 MINUTE)),
  (18, 5, 'CLIENT', 'Comment obtenir un code promo ?', DATE_ADD(@c5, INTERVAL 3 MINUTE)),
  (19, 5, 'BOT', '(Réponse simulée) D''après l''article « Utiliser un code promotionnel » : Saisissez votre code dans le champ « Code promo » à l''étape du panier. Un seul code est utilisable par commande et il ne se cumule pas avec les soldes.', DATE_ADD(@c5, INTERVAL 4 MINUTE)),
  (20, 5, 'BOT', 'Votre demande a été transmise à un agent. Il vous répondra dès que possible.', DATE_ADD(@c5, INTERVAL 5 MINUTE)),
  (21, 5, 'CLIENT', 'Merci, j''attends un conseiller.', DATE_ADD(@c5, INTERVAL 7 MINUTE)),
  (22, 6, 'BOT', 'Bonjour ! Posez-moi votre question, je cherche la réponse dans nos articles d''aide.', DATE_ADD(@c6, INTERVAL 1 MINUTE)),
  (23, 6, 'CLIENT', 'Mon colis est indiqué livré mais je ne l''ai pas reçu', DATE_ADD(@c6, INTERVAL 3 MINUTE)),
  (24, 6, 'BOT', '(Réponse simulée) D''après l''article « Mon colis est en retard ou perdu » : Si votre colis n''est pas arrivé 7 jours après la date prévue, contactez le support avec votre numéro de commande. Nous ouvrons une enquête auprès du transporteur, puis nous vous renvoyons un colis ou nous vous remboursons sous 5 jours ouvrés.', DATE_ADD(@c6, INTERVAL 4 MINUTE)),
  (25, 6, 'BOT', 'Votre demande a été transmise à un agent. Il vous répondra dès que possible.', DATE_ADD(@c6, INTERVAL 5 MINUTE)),
  (26, 6, 'BOT', 'L''agent Agent Démo a pris en charge votre conversation.', DATE_ADD(@c6, INTERVAL 6 MINUTE)),
  (27, 6, 'AGENT', 'Bonjour Salma, je vérifie avec le transporteur. Pouvez-vous me confirmer votre adresse de livraison ?', DATE_ADD(@c6, INTERVAL 8 MINUTE)),
  (28, 6, 'CLIENT', 'Oui, c''est bien l''adresse enregistrée dans mon compte.', DATE_ADD(@c6, INTERVAL 10 MINUTE)),
  (29, 7, 'BOT', 'Bonjour ! Posez-moi votre question, je cherche la réponse dans nos articles d''aide.', DATE_ADD(@c7, INTERVAL 1 MINUTE)),
  (30, 7, 'CLIENT', 'Je veux retourner un produit défectueux', DATE_ADD(@c7, INTERVAL 3 MINUTE)),
  (31, 7, 'BOT', '(Réponse simulée) D''après l''article « Retourner un produit » : Vous avez 30 jours après la réception pour retourner un article non utilisé, dans son emballage d''origine. Demandez une étiquette de retour depuis « Mes commandes ». Les frais de retour sont offerts.', DATE_ADD(@c7, INTERVAL 4 MINUTE)),
  (32, 7, 'BOT', 'Votre demande a été transmise à un agent. Il vous répondra dès que possible.', DATE_ADD(@c7, INTERVAL 5 MINUTE)),
  (33, 7, 'BOT', 'L''agent Agent Démo a pris en charge votre conversation.', DATE_ADD(@c7, INTERVAL 6 MINUTE)),
  (34, 7, 'AGENT', 'Bonjour, désolé pour ce désagrément. Je vous envoie une étiquette de retour prépayée par e-mail.', DATE_ADD(@c7, INTERVAL 8 MINUTE)),
  (35, 7, 'CLIENT', 'Merci beaucoup !', DATE_ADD(@c7, INTERVAL 10 MINUTE)),
  (36, 7, 'AGENT', 'Le remboursement sera effectué dès réception du colis. Bonne journée !', DATE_ADD(@c7, INTERVAL 12 MINUTE)),
  (37, 7, 'BOT', 'La conversation est terminée. Vous pouvez maintenant la noter.', DATE_ADD(@c7, INTERVAL 13 MINUTE)),
  (38, 8, 'BOT', 'Bonjour ! Posez-moi votre question, je cherche la réponse dans nos articles d''aide.', DATE_ADD(@c8, INTERVAL 1 MINUTE)),
  (39, 8, 'CLIENT', 'Mon paiement a été refusé trois fois', DATE_ADD(@c8, INTERVAL 3 MINUTE)),
  (40, 8, 'BOT', '(Réponse simulée) D''après l''article « Mon paiement a été refusé » : Vérifiez le numéro de carte, la date d''expiration et le plafond de paiement. Certaines banques demandent une validation dans leur application mobile. Essayez un autre moyen de paiement ou contactez votre banque.', DATE_ADD(@c8, INTERVAL 4 MINUTE)),
  (41, 8, 'BOT', 'Votre demande a été transmise à un agent. Il vous répondra dès que possible.', DATE_ADD(@c8, INTERVAL 5 MINUTE)),
  (42, 8, 'BOT', 'L''agent Karim Benali a pris en charge votre conversation.', DATE_ADD(@c8, INTERVAL 6 MINUTE)),
  (43, 8, 'AGENT', 'Je vois une tentative bloquée par votre banque. Validez l''opération dans votre application bancaire, puis réessayez.', DATE_ADD(@c8, INTERVAL 8 MINUTE)),
  (44, 8, 'CLIENT', 'Ça a marché, merci !', DATE_ADD(@c8, INTERVAL 10 MINUTE)),
  (45, 8, 'BOT', 'La conversation est terminée. Vous pouvez maintenant la noter.', DATE_ADD(@c8, INTERVAL 11 MINUTE)),
  (46, 9, 'BOT', 'Bonjour ! Posez-moi votre question, je cherche la réponse dans nos articles d''aide.', DATE_ADD(@c9, INTERVAL 1 MINUTE)),
  (47, 9, 'CLIENT', 'Puis-je annuler ma commande ?', DATE_ADD(@c9, INTERVAL 3 MINUTE)),
  (48, 9, 'BOT', '(Réponse simulée) D''après l''article « Annuler ma commande » : Vous pouvez annuler une commande tant qu''elle n''est pas expédiée, depuis « Mes commandes » avec le bouton « Annuler ». Le remboursement est alors automatique. Si la commande est déjà expédiée, utilisez la procédure de retour.', DATE_ADD(@c9, INTERVAL 4 MINUTE)),
  (49, 9, 'BOT', 'Votre demande a été transmise à un agent. Il vous répondra dès que possible.', DATE_ADD(@c9, INTERVAL 5 MINUTE)),
  (50, 9, 'BOT', 'L''agent Karim Benali a pris en charge votre conversation.', DATE_ADD(@c9, INTERVAL 6 MINUTE)),
  (51, 9, 'AGENT', 'Votre commande n''est pas encore expédiée : je l''annule maintenant.', DATE_ADD(@c9, INTERVAL 8 MINUTE)),
  (52, 9, 'BOT', 'La conversation est terminée. Vous pouvez maintenant la noter.', DATE_ADD(@c9, INTERVAL 9 MINUTE)),
  (53, 10, 'BOT', 'Bonjour ! Posez-moi votre question, je cherche la réponse dans nos articles d''aide.', DATE_ADD(@c10, INTERVAL 1 MINUTE)),
  (54, 10, 'CLIENT', 'Comment supprimer mon compte ?', DATE_ADD(@c10, INTERVAL 3 MINUTE)),
  (55, 10, 'BOT', '(Réponse simulée) D''après l''article « Supprimer mon compte » : Pour supprimer votre compte, contactez le support depuis votre espace client. La suppression est définitive et efface votre historique de commandes sous 30 jours.', DATE_ADD(@c10, INTERVAL 4 MINUTE)),
  (56, 10, 'BOT', 'Votre demande a été transmise à un agent. Il vous répondra dès que possible.', DATE_ADD(@c10, INTERVAL 5 MINUTE)),
  (57, 10, 'BOT', 'L''agent Agent Démo a pris en charge votre conversation.', DATE_ADD(@c10, INTERVAL 6 MINUTE)),
  (58, 10, 'AGENT', 'Je transmets votre demande à l''équipe concernée, elle sera traitée sous 30 jours.', DATE_ADD(@c10, INTERVAL 8 MINUTE)),
  (59, 10, 'CLIENT', 'D''accord, merci.', DATE_ADD(@c10, INTERVAL 10 MINUTE)),
  (60, 10, 'BOT', 'La conversation est terminée. Vous pouvez maintenant la noter.', DATE_ADD(@c10, INTERVAL 11 MINUTE)),
  (61, 11, 'BOT', 'Bonjour ! Posez-moi votre question, je cherche la réponse dans nos articles d''aide.', DATE_ADD(@c11, INTERVAL 1 MINUTE)),
  (62, 11, 'CLIENT', 'Recette de pizza', DATE_ADD(@c11, INTERVAL 3 MINUTE)),
  (63, 11, 'BOT', 'Je n''ai pas trouvé de réponse dans nos articles d''aide. Pouvez-vous reformuler votre question ? Vous pouvez aussi demander à parler à un agent.', DATE_ADD(@c11, INTERVAL 4 MINUTE)),
  (64, 11, 'CLIENT', 'Quel est le délai de remboursement ?', DATE_ADD(@c11, INTERVAL 6 MINUTE)),
  (65, 11, 'BOT', '(Réponse simulée) D''après l''article « Délai de remboursement » : Le remboursement est effectué sous 5 à 10 jours ouvrés après la réception de votre retour, sur le moyen de paiement utilisé pour la commande. Vous recevez un e-mail de confirmation.', DATE_ADD(@c11, INTERVAL 7 MINUTE)),
  (66, 12, 'BOT', 'Bonjour ! Posez-moi votre question, je cherche la réponse dans nos articles d''aide.', DATE_ADD(@c12, INTERVAL 1 MINUTE)),
  (67, 12, 'CLIENT', 'Livraison gratuite à partir de combien ?', DATE_ADD(@c12, INTERVAL 3 MINUTE)),
  (68, 12, 'BOT', '(Réponse simulée) D''après l''article « Frais de port et livraison gratuite » : Les frais de port sont de 4,90 € en livraison standard et de 9,90 € en livraison express. La livraison standard est offerte dès 49 € d''achat.', DATE_ADD(@c12, INTERVAL 4 MINUTE)),
  (69, 13, 'BOT', 'Bonjour ! Posez-moi votre question, je cherche la réponse dans nos articles d''aide.', DATE_ADD(@c13, INTERVAL 1 MINUTE)),
  (70, 13, 'CLIENT', 'J''ai oublié mon mot de passe', DATE_ADD(@c13, INTERVAL 3 MINUTE)),
  (71, 13, 'BOT', '(Réponse simulée) D''après l''article « Mot de passe oublié » : Sur la page de connexion, cliquez sur « Mot de passe oublié » et saisissez votre e-mail. Vous recevez un lien valable une heure pour choisir un nouveau mot de passe.', DATE_ADD(@c13, INTERVAL 4 MINUTE)),
  (72, 14, 'BOT', 'Bonjour ! Posez-moi votre question, je cherche la réponse dans nos articles d''aide.', DATE_ADD(@c14, INTERVAL 1 MINUTE)),
  (73, 14, 'CLIENT', 'Quelle est la garantie sur mes produits ?', DATE_ADD(@c14, INTERVAL 3 MINUTE)),
  (74, 14, 'BOT', '(Réponse simulée) D''après l''article « Garantie légale et commerciale » : Tous nos produits bénéficient de la garantie légale de conformité de 2 ans. Certains appareils électroniques ont une garantie commerciale de 3 ans. Conservez votre facture : elle sert de preuve d''achat.', DATE_ADD(@c14, INTERVAL 4 MINUTE)),
  (75, 15, 'BOT', 'Bonjour ! Posez-moi votre question, je cherche la réponse dans nos articles d''aide.', DATE_ADD(@c15, INTERVAL 1 MINUTE)),
  (76, 15, 'CLIENT', 'Comment modifier mon adresse de livraison ?', DATE_ADD(@c15, INTERVAL 3 MINUTE)),
  (77, 15, 'BOT', '(Réponse simulée) D''après l''article « Modifier mon adresse de livraison » : Tant que la commande n''est pas expédiée, vous pouvez modifier l''adresse depuis « Mes commandes ». Une fois le colis expédié, contactez le transporteur en indiquant votre numéro de suivi.', DATE_ADD(@c15, INTERVAL 4 MINUTE)),
  (78, 16, 'BOT', 'Bonjour ! Posez-moi votre question, je cherche la réponse dans nos articles d''aide.', DATE_ADD(@c16, INTERVAL 1 MINUTE)),
  (79, 16, 'CLIENT', 'recette de pizza', DATE_ADD(@c16, INTERVAL 3 MINUTE)),
  (80, 16, 'BOT', 'Je n''ai pas trouvé de réponse dans nos articles d''aide. Pouvez-vous reformuler votre question ? Vous pouvez aussi demander à parler à un agent.', DATE_ADD(@c16, INTERVAL 4 MINUTE));

-- ---------- Sources des réponses du bot ----------
INSERT INTO message_source (message_id, article_id) VALUES
  (3, 1),
  (3, 2),
  (3, 3),
  (6, 6),
  (6, 8),
  (8, 7),
  (19, 9),
  (19, 6),
  (24, 5),
  (24, 1),
  (31, 14),
  (31, 15),
  (40, 8),
  (40, 6),
  (48, 16),
  (55, 13),
  (65, 15),
  (65, 14),
  (68, 3),
  (68, 2),
  (71, 11),
  (71, 10),
  (74, 17),
  (77, 4),
  (77, 1);

-- ---------- Vérification : nombre de lignes par table ----------
SELECT 'utilisateur' AS `table`, COUNT(*) AS lignes FROM utilisateur
UNION ALL SELECT 'categorie', COUNT(*) FROM categorie
UNION ALL SELECT 'mot_cle', COUNT(*) FROM mot_cle
UNION ALL SELECT 'article', COUNT(*) FROM article
UNION ALL SELECT 'article_mot_cle', COUNT(*) FROM article_mot_cle
UNION ALL SELECT 'conversation', COUNT(*) FROM conversation
UNION ALL SELECT 'message', COUNT(*) FROM message
UNION ALL SELECT 'message_source', COUNT(*) FROM message_source;
