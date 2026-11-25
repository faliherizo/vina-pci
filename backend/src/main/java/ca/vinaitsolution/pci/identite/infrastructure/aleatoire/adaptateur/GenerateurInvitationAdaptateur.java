package ca.vinaitsolution.pci.identite.infrastructure.aleatoire.adaptateur;

import ca.vinaitsolution.pci.identite.application.port.GenerateurInvitation;
import ca.vinaitsolution.pci.identite.domaine.valeur.CodeInvitation;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Base64;

/** 256 bits imprévisibles, en Base64 URL. */
@Component
public class GenerateurInvitationAdaptateur implements GenerateurInvitation {

    private static final int OCTETS = 32;

    private final SecureRandom aleatoire = new SecureRandom();

    @Override
    public CodeInvitation nouveau() {
        byte[] octets = new byte[OCTETS];
        aleatoire.nextBytes(octets);
        return new CodeInvitation(Base64.getUrlEncoder().withoutPadding().encodeToString(octets));
    }
}
