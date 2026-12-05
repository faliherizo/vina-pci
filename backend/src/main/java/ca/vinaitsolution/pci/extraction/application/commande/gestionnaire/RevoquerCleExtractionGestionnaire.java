package ca.vinaitsolution.pci.extraction.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.extraction.application.commande.RevoquerCleExtractionCommande;
import ca.vinaitsolution.pci.extraction.domaine.entite.CleExtraction;
import ca.vinaitsolution.pci.extraction.domaine.exception.CleExtractionDejaRevoquee;
import ca.vinaitsolution.pci.extraction.domaine.exception.CleExtractionIntrouvable;
import ca.vinaitsolution.pci.extraction.domaine.port.CleExtractionRepository;
import ca.vinaitsolution.pci.extraction.domaine.valeur.CleExtractionId;

/** Révoque une clé de la personne connectée (ST-45) : effet à la requête suivante ; 404 pour la clé d'une autre, 422 si déjà révoquée. */
public class RevoquerCleExtractionGestionnaire {

    private final CleExtractionRepository cles;
    private final Horloge horloge;

    public RevoquerCleExtractionGestionnaire(CleExtractionRepository cles, Horloge horloge) {
        this.cles = cles;
        this.horloge = horloge;
    }

    public void traiter(RevoquerCleExtractionCommande commande) {
        CleExtraction cle = cles.charger(commande.locataire(), new CleExtractionId(commande.cle())).orElseThrow(CleExtractionIntrouvable::new);
        cle.revoquer(commande.auteur(), horloge.maintenant());
        if (!cles.revoquer(cle)) {
            throw new CleExtractionDejaRevoquee();
        }
    }
}
