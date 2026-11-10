package ca.vinaitsolution.pci.commun.application.port;

import java.util.UUID;

/** Seule source d'identifiants techniques (non prédictibles) ; injectée pour des tests déterministes. */
public interface GenerateurIdentifiant {

    UUID nouveau();
}
