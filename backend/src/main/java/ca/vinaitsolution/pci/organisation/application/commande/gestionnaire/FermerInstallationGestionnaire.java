package ca.vinaitsolution.pci.organisation.application.commande.gestionnaire;

import ca.vinaitsolution.pci.organisation.application.commande.FermerInstallationCommande;
import ca.vinaitsolution.pci.organisation.domaine.entite.Installation;
import ca.vinaitsolution.pci.organisation.domaine.exception.InstallationIntrouvable;
import ca.vinaitsolution.pci.organisation.domaine.port.InstallationRepository;

public class FermerInstallationGestionnaire {

    private final InstallationRepository installations;

    public FermerInstallationGestionnaire(InstallationRepository installations) {
        this.installations = installations;
    }

    public void traiter(FermerInstallationCommande commande) {
        Installation installation = installations.charger(commande.locataire(), commande.installation())
                .orElseThrow(InstallationIntrouvable::new);
        installation.fermer(commande.date());
        installations.mettreAJour(installation);
    }
}
