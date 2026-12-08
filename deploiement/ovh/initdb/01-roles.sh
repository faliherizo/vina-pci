#!/bin/sh
# Premier démarrage de la base du palier OVH (volume vide) : rôle de connexion de l'API soumis à la RLS (ni propriétaire, ni
# superutilisateur, ni BYPASSRLS — ADR 0004) et base de Keycloak. Les mots de passe viennent du .env du palier, tirés sur le serveur ;
# ils passent par des variables psql (:'…'), jamais par concaténation dans le SQL.
set -eu
psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" \
  -v mdp_application="$PCI_DB_MOT_DE_PASSE" -v mdp_keycloak="$PCI_KEYCLOAK_DB_MOT_DE_PASSE" <<'SQL'
CREATE ROLE pci_application LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE NOBYPASSRLS PASSWORD :'mdp_application';
CREATE ROLE keycloak LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE PASSWORD :'mdp_keycloak';
CREATE DATABASE keycloak OWNER keycloak;
SQL
