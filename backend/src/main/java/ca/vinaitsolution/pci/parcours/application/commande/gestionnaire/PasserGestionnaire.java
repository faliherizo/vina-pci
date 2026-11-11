package ca.vinaitsolution.pci.parcours.application.commande.gestionnaire;

import ca.vinaitsolution.pci.parcours.application.commande.PasserCommande;
import ca.vinaitsolution.pci.parcours.application.vue.PassageVue;
import ca.vinaitsolution.pci.parcours.domaine.entite.Sejour;
import ca.vinaitsolution.pci.parcours.domaine.exception.SejourIntrouvable;
import ca.vinaitsolution.pci.parcours.domaine.port.SejourRepository;
import ca.vinaitsolution.pci.parcours.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NumeroVisite;
import ca.vinaitsolution.pci.parcours.domaine.valeur.UniteRef;

import java.util.UUID;

/** Transfert (A02) ou sortie (A03) d'un séjour existant de l'installation. */
public class PasserGestionnaire {

    private final SejourRepository sejours;

    public PasserGestionnaire(SejourRepository sejours) {
        this.sejours = sejours;
    }

    public void traiter(PasserCommande commande) {
        PassageVue passage = commande.passage();
        Sejour sejour = sejours.parNumero(commande.locataire(), new InstallationRef(UUID.fromString(passage.installationId())),
                new NumeroVisite(passage.numeroVisite())).orElseThrow(SejourIntrouvable::new);
        passage.uniteId().ifPresentOrElse(
                unite -> sejour.transferer(new UniteRef(UUID.fromString(unite)), passage.moment()),
                () -> sejour.sortir(passage.moment()));
        sejours.mettreAJour(sejour);
    }
}
