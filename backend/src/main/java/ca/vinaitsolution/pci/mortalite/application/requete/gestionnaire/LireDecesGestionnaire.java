package ca.vinaitsolution.pci.mortalite.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.mortalite.application.port.RegistreDeces;
import ca.vinaitsolution.pci.mortalite.application.requete.LireDecesRequete;
import ca.vinaitsolution.pci.mortalite.application.vue.DecesVue;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.PermissionMortalite;

import java.util.Optional;

/** Décès actif affiché dans la fiche du patient (ST-22, CA-1) ; un décès d'une installation hors portée n'est pas montré. */
public class LireDecesGestionnaire {

    private final RegistreDeces registre;
    private final PorteeUtilisateur portee;

    public LireDecesGestionnaire(RegistreDeces registre, PorteeUtilisateur portee) {
        this.registre = registre;
        this.portee = portee;
    }

    public Optional<DecesVue> traiter(LireDecesRequete requete) {
        return registre.decesActif(requete.locataire(), new PatientRef(requete.patient()))
                .filter(deces -> portee.autorise(PermissionMortalite.LIRE.code(), deces.constat().installationId().toString()));
    }
}
