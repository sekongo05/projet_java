-- Schéma PostgreSQL — PrésenTIC (Application de Gestion des Présences — ESATIC)
-- Règle globale : Soft Delete (is_deleted BOOLEAN NOT NULL DEFAULT FALSE) sur chaque table.
-- Les contraintes d'unicité sont des index uniques partiels (WHERE is_deleted = FALSE)
-- afin qu'un enregistrement supprimé logiquement ne bloque pas une ré-création ultérieure.

CREATE TABLE IF NOT EXISTS utilisateur (
    id                 SERIAL PRIMARY KEY,
    nom                VARCHAR(100) NOT NULL,
    prenom             VARCHAR(100) NOT NULL,
    login              VARCHAR(100) NOT NULL,
    mot_de_passe_hash  VARCHAR(255) NOT NULL,
    role               VARCHAR(30)  NOT NULL CHECK (role IN ('ADMINISTRATEUR', 'ENSEIGNANT')),
    email              VARCHAR(150),
    telephone          VARCHAR(50),
    is_deleted         BOOLEAN      NOT NULL DEFAULT FALSE
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_utilisateur_login_actif
    ON utilisateur (login)
    WHERE is_deleted = FALSE;

CREATE TABLE IF NOT EXISTS classe (
    id               SERIAL PRIMARY KEY,
    code             VARCHAR(50)  NOT NULL,
    libelle          VARCHAR(150) NOT NULL,
    annee_academique VARCHAR(20)  NOT NULL,
    is_deleted       BOOLEAN      NOT NULL DEFAULT FALSE
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_classe_code_actif
    ON classe (code)
    WHERE is_deleted = FALSE;

CREATE TABLE IF NOT EXISTS matiere (
    id         SERIAL PRIMARY KEY,
    code       VARCHAR(50)  NOT NULL,
    libelle    VARCHAR(150) NOT NULL,
    is_deleted BOOLEAN      NOT NULL DEFAULT FALSE
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_matiere_code_actif
    ON matiere (code)
    WHERE is_deleted = FALSE;

CREATE TABLE IF NOT EXISTS etudiant (
    id         SERIAL PRIMARY KEY,
    matricule  VARCHAR(50)  NOT NULL,
    nom        VARCHAR(100) NOT NULL,
    prenom     VARCHAR(100) NOT NULL,
    id_classe  INTEGER      NOT NULL REFERENCES classe (id),
    is_deleted BOOLEAN      NOT NULL DEFAULT FALSE
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_etudiant_matricule_actif
    ON etudiant (matricule)
    WHERE is_deleted = FALSE;

CREATE TABLE IF NOT EXISTS affectation (
    id            SERIAL PRIMARY KEY,
    id_classe     INTEGER NOT NULL REFERENCES classe (id),
    id_matiere    INTEGER NOT NULL REFERENCES matiere (id),
    id_enseignant INTEGER NOT NULL REFERENCES utilisateur (id),
    is_deleted    BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_affectation_classe_matiere_actif
    ON affectation (id_classe, id_matiere)
    WHERE is_deleted = FALSE;

CREATE TABLE IF NOT EXISTS fiche_appel (
    id                     SERIAL PRIMARY KEY,
    date_heure             TIMESTAMP    NOT NULL,
    id_enseignant          INTEGER      NOT NULL REFERENCES utilisateur (id),
    id_classe              INTEGER      REFERENCES classe (id),
    id_matiere             INTEGER      REFERENCES matiere (id),
    enseignant_nom_complet VARCHAR(200) NOT NULL,
    classe_libelle         VARCHAR(150) NOT NULL,
    matiere_libelle        VARCHAR(150) NOT NULL,
    creneau_horaire        VARCHAR(60),
    is_deleted             BOOLEAN      NOT NULL DEFAULT FALSE
);

ALTER TABLE fiche_appel
    ADD COLUMN IF NOT EXISTS creneau_horaire VARCHAR(60);

CREATE TABLE IF NOT EXISTS ligne_presence (
    id             SERIAL PRIMARY KEY,
    id_fiche_appel INTEGER      NOT NULL REFERENCES fiche_appel (id),
    matricule      VARCHAR(50)  NOT NULL,
    nom            VARCHAR(100) NOT NULL,
    prenom         VARCHAR(100) NOT NULL,
    statut         VARCHAR(20)  NOT NULL CHECK (statut IN ('PRESENT', 'ABSENT')),
    is_deleted     BOOLEAN      NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS parametre (
    cle    VARCHAR(100) PRIMARY KEY,
    valeur TEXT         NOT NULL
);
