package ca.vinaitsolution.pci.integration.domaine.service;

import java.util.ArrayList;
import java.util.List;

/**
 * Lecture d'un texte CSV (RFC 4180, ST-29) : champs entre guillemets (guillemet doublé pour un guillemet, séparateur et fin de ligne
 * permis à l'intérieur), fins de ligne CRLF ou LF, marque d'ordre d'octets ignorée, lignes entièrement vides ignorées.
 */
public final class LectureCsv {

    private static final char GUILLEMET = '"';
    private static final char MARQUE_ORDRE = '﻿';

    private LectureCsv() {
    }

    public static List<List<String>> lire(String texte, char separateur) {
        Lecteur lecteur = new Lecteur(texte.isEmpty() || texte.charAt(0) != MARQUE_ORDRE ? texte : texte.substring(1), separateur);
        return lecteur.toutes();
    }

    /** Automate de lecture, propre à un texte. */
    private static final class Lecteur {

        private final String texte;
        private final char separateur;
        private final List<List<String>> lignes = new ArrayList<>();
        private List<String> ligne = new ArrayList<>();
        private final StringBuilder champ = new StringBuilder();
        private boolean estEntreGuillemets;
        private int position;

        Lecteur(String texte, char separateur) {
            this.texte = texte;
            this.separateur = separateur;
        }

        List<List<String>> toutes() {
            while (position < texte.length()) {
                char courant = texte.charAt(position++);
                if (estEntreGuillemets) {
                    entreGuillemets(courant);
                } else {
                    horsGuillemets(courant);
                }
            }
            terminerLigne();
            return lignes;
        }

        private void entreGuillemets(char courant) {
            if (courant != GUILLEMET) {
                champ.append(courant);
            } else if (position < texte.length() && texte.charAt(position) == GUILLEMET) {
                champ.append(GUILLEMET);
                position++;
            } else {
                estEntreGuillemets = false;
            }
        }

        private void horsGuillemets(char courant) {
            if (courant == GUILLEMET && champ.isEmpty()) {
                estEntreGuillemets = true;
            } else if (courant == separateur) {
                terminerChamp();
            } else if (courant == '\n') {
                terminerLigne();
            } else if (courant != '\r') {
                champ.append(courant);
            }
        }

        private void terminerChamp() {
            ligne.add(champ.toString());
            champ.setLength(0);
        }

        private void terminerLigne() {
            terminerChamp();
            if (ligne.stream().anyMatch(valeur -> !valeur.isBlank())) {
                lignes.add(List.copyOf(ligne));
            }
            ligne = new ArrayList<>();
        }
    }
}
