package ca.vinaitsolution.pci.extraction.application.port;

import ca.vinaitsolution.pci.extraction.domaine.valeur.EmpreinteSecret;
import ca.vinaitsolution.pci.extraction.domaine.valeur.SecretCle;

/** Secret de clé imprévisible et son empreinte, seule conservée (injectés : tests déterministes). */
public interface GenerateurSecret {

    SecretCle nouveau();

    /** Empreinte stable du secret (SHA-256 en production). */
    EmpreinteSecret empreinte(SecretCle secret);
}
