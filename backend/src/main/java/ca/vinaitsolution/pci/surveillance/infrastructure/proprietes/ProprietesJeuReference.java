package ca.vinaitsolution.pci.surveillance.infrastructure.proprietes;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Emplacement du jeu de définitions de référence livré par l'éditeur (ST-31, ADR 0045) : ressource de l'application par défaut,
 * remplaçable par un fichier (correctif de révision INSPQ sans recompilation) ; vide : aucun jeu.
 */
@ConfigurationProperties("pci.surveillance.jeu-reference")
public record ProprietesJeuReference(String emplacement) {

    public static final String PAR_DEFAUT = "classpath:surveillance/jeu-definitions-reference.json";

    public ProprietesJeuReference {
        emplacement = emplacement == null ? PAR_DEFAUT : emplacement.strip();
    }
}
