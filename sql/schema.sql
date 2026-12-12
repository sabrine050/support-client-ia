-- =====================================================================
-- Support client IA : création de la base et des tables (MySQL 8)
--
-- A exécuter dans MySQL Workbench (File > Open SQL Script, puis l'éclair).
-- ATTENTION : ce script SUPPRIME puis recrée toutes les tables de l'application.
-- Ordre : 1) schema.sql   2) donnees-demo.sql
-- =====================================================================

CREATE DATABASE IF NOT EXISTS support_client_ia
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE support_client_ia;
SET NAMES utf8mb4;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS message_source;
DROP TABLE IF EXISTS message;
DROP TABLE IF EXISTS conversation;
DROP TABLE IF EXISTS article_mot_cle;
DROP TABLE IF EXISTS article;
DROP TABLE IF EXISTS mot_cle;
DROP TABLE IF EXISTS categorie;
DROP TABLE IF EXISTS utilisateur;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------
-- Comptes : le mot de passe est stocké haché (BCrypt), jamais en clair
-- ---------------------------------------------------------------------
CREATE TABLE utilisateur (
    id                  BIGINT       NOT NULL AUTO_INCREMENT,
    nom                 VARCHAR(100) NOT NULL,
    email               VARCHAR(150) NOT NULL,
    mot_de_passe_hash   VARCHAR(100) NOT NULL,
    role                ENUM('ADMIN','AGENT','CLIENT') NOT NULL,
    actif               BIT(1)       NOT NULL,
    date_creation       DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT UKrma38wvnqfaf66vvmi57c71lo UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- Base de connaissances : catégories, mots-clés, articles
-- ---------------------------------------------------------------------
CREATE TABLE categorie (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    nom         VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    PRIMARY KEY (id),
    CONSTRAINT UK89y3d23ia9ruhfhdmya9aspq7 UNIQUE (nom)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE mot_cle (
    id      BIGINT      NOT NULL AUTO_INCREMENT,
    libelle VARCHAR(50) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_mot_cle_libelle UNIQUE (libelle)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE article (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    titre         VARCHAR(200) NOT NULL,
    contenu       TEXT         NOT NULL,
    publie        BIT(1)       NOT NULL,
    date_creation DATETIME(6)  NOT NULL,
    categorie_id  BIGINT,
    auteur_id     BIGINT,
    PRIMARY KEY (id),
    CONSTRAINT fk_article_categorie FOREIGN KEY (categorie_id) REFERENCES categorie (id),
    CONSTRAINT fk_article_auteur    FOREIGN KEY (auteur_id)    REFERENCES utilisateur (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE article_mot_cle (
    article_id BIGINT NOT NULL,
    mot_cle_id BIGINT NOT NULL,
    PRIMARY KEY (article_id, mot_cle_id),
    CONSTRAINT fk_amc_article FOREIGN KEY (article_id) REFERENCES article (id),
    CONSTRAINT fk_amc_mot_cle FOREIGN KEY (mot_cle_id) REFERENCES mot_cle (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- Conversations et messages
-- `version` : verrou optimiste (@Version) pour la prise en charge exclusive
-- ---------------------------------------------------------------------
CREATE TABLE conversation (
    id                  BIGINT      NOT NULL AUTO_INCREMENT,
    client_id           BIGINT      NOT NULL,
    agent_id            BIGINT,
    statut              ENUM('BOT','CLOSE','EN_ATTENTE','PRISE_EN_CHARGE') NOT NULL,
    echecs_consecutifs  INT         NOT NULL,
    date_debut          DATETIME(6) NOT NULL,
    date_fin            DATETIME(6),
    satisfaction        INT,
    version             BIGINT      NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_conversation_client FOREIGN KEY (client_id) REFERENCES utilisateur (id),
    CONSTRAINT fk_conversation_agent  FOREIGN KEY (agent_id)  REFERENCES utilisateur (id),
    CONSTRAINT ck_conversation_satisfaction CHECK (satisfaction >= 1 AND satisfaction <= 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE message (
    id              BIGINT      NOT NULL AUTO_INCREMENT,
    conversation_id BIGINT      NOT NULL,
    expediteur      ENUM('AGENT','BOT','CLIENT') NOT NULL,
    contenu         TEXT        NOT NULL,
    date_envoi      DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_message_conversation FOREIGN KEY (conversation_id) REFERENCES conversation (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Articles utilisés par le bot pour une réponse (les "sources" affichées au client)
CREATE TABLE message_source (
    message_id BIGINT NOT NULL,
    article_id BIGINT NOT NULL,
    PRIMARY KEY (message_id, article_id),
    CONSTRAINT fk_ms_message FOREIGN KEY (message_id) REFERENCES message (id),
    CONSTRAINT fk_ms_article FOREIGN KEY (article_id) REFERENCES article (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Index utiles aux requêtes de l'application
CREATE INDEX idx_conversation_client ON conversation (client_id, date_debut);
CREATE INDEX idx_conversation_statut ON conversation (statut);
CREATE INDEX idx_message_conversation ON message (conversation_id, date_envoi);
