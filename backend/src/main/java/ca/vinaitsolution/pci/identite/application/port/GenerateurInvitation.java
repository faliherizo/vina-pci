package ca.vinaitsolution.pci.identite.application.port;

import ca.vinaitsolution.pci.identite.domaine.valeur.CodeInvitation;

/** Code d'invitation imprévisible. */
public interface GenerateurInvitation {

    CodeInvitation nouveau();
}
