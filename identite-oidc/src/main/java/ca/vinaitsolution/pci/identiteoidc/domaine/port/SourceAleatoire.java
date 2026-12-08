package ca.vinaitsolution.pci.identiteoidc.domaine.port;

/** Aléatoire injecté : cryptographique en production, déterministe dans les tests. */
public interface SourceAleatoire {

    /** {@code nombre} octets aléatoires. */
    byte[] octets(int nombre);

    /** Entier uniforme dans {@code [0, borneExclue)}. */
    int entier(int borneExclue);
}
