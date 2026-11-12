package ca.vinaitsolution.pci.exposition.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.exposition.application.commande.RetirerExpositionCommande;
import ca.vinaitsolution.pci.exposition.domaine.entite.Exposition;
import ca.vinaitsolution.pci.exposition.domaine.exception.ExpositionIntrouvable;
import ca.vinaitsolution.pci.exposition.domaine.port.ExpositionRepository;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ExpositionId;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PermissionExposition;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Signature;

import java.time.LocalDateTime;

/**
 * Retire une exposition (ST-03 bis, règle 2, CA-2) : exposition de ce patient, dans la portée de gestion (404 sinon), fin non
 * future et ≥ début, une seule fois (422).
 */
public class RetirerExpositionGestionnaire {

    static final String FIN_REQUISE = "exposition.fin-requise";
    static final String FIN_FUTURE = "exposition.fin-future";

    private final ExpositionRepository expositions;
    private final PorteeUtilisateur portee;
    private final Horloge horloge;

    public RetirerExpositionGestionnaire(ExpositionRepository expositions, PorteeUtilisateur portee, Horloge horloge) {
        this.expositions = expositions;
        this.portee = portee;
        this.horloge = horloge;
    }

    public void traiter(RetirerExpositionCommande commande) {
        Exposition exposition = expositions.charger(commande.locataire(), new ExpositionId(commande.cible().exposition()))
                .filter(trouvee -> trouvee.declaration().patient().valeur().equals(commande.cible().patient()))
                .filter(trouvee -> portee.autorise(PermissionExposition.GERER.code(),
                        trouvee.declaration().installation().valeur().toString()))
                .orElseThrow(ExpositionIntrouvable::new);
        LocalDateTime fin = commande.fin().orElseThrow(() -> ValidationEchouee.surLeChamp("fin", FIN_REQUISE));
        if (fin.toLocalDate().isAfter(horloge.aujourdhui())) {
            throw ValidationEchouee.surLeChamp("fin", FIN_FUTURE);
        }
        exposition.retirer(new Exposition.Retrait(fin, new Signature(commande.auteur(), horloge.maintenant())));
        expositions.mettreAJour(exposition);
    }
}
