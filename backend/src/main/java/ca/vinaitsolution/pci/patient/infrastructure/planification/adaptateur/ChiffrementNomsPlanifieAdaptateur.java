package ca.vinaitsolution.pci.patient.infrastructure.planification.adaptateur;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.journal.ContexteJournal;
import ca.vinaitsolution.pci.locataire.application.port.RepertoireLocatairesActifs;
import ca.vinaitsolution.pci.patient.application.commande.ChiffrerNomsEnClairCommande;
import ca.vinaitsolution.pci.patient.application.commande.gestionnaire.ChiffrerNomsEnClairGestionnaire;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.UUID;

/**
 * Chiffrement planifié des noms écrits avant l'ADR 0040 : un passage par tenant actif, lot après lot, chaque lot dans sa
 * transaction, jusqu'à épuisement. Déclenché par {@code ConfigurationPlanificationPatient}.
 */
public class ChiffrementNomsPlanifieAdaptateur {

    private static final Logger JOURNAL = LoggerFactory.getLogger(ChiffrementNomsPlanifieAdaptateur.class);

    private final RepertoireLocatairesActifs locataires;
    private final ChiffrerNomsEnClairGestionnaire chiffrement;
    private final TransactionTemplate transaction;
    private final int lot;

    public ChiffrementNomsPlanifieAdaptateur(RepertoireLocatairesActifs locataires, ChiffrerNomsEnClairGestionnaire chiffrement,
                                             TransactionTemplate transaction, int lot) {
        this.locataires = locataires;
        this.chiffrement = chiffrement;
        this.transaction = transaction;
        this.lot = lot;
    }

    public void chiffrer() {
        try (ContexteJournal.Portee portee = ContexteJournal.passage("patient.chiffrement-noms")) {
            Page<String> page = locataires.actifs(new Pagination(1, Pagination.TAILLE_MAXIMALE));
            page.elements().forEach(this::servir);
            for (int numero = 2; numero <= page.totalPages(); numero++) {
                locataires.actifs(new Pagination(numero, Pagination.TAILLE_MAXIMALE)).elements().forEach(this::servir);
            }
        }
    }

    private void servir(String locataire) {
        try (ContexteJournal.Portee portee = ContexteJournal.locataire(locataire)) {
            servirSansInterrompre(locataire);
        }
    }

    /**
     * Un tenant en échec est journalisé et n'empêche pas de servir les suivants (MT-02 bis, règle 4). Seule la classe de l'exception est
     * journalisée : son message ou sa trace peut reprendre la ligne refusée par la base, donc le nom en clair (normes §3.4).
     */
    private void servirSansInterrompre(String locataire) {
        try {
            chiffrerTout(new LocataireId(UUID.fromString(locataire)));
        } catch (DataAccessException indisponible) {
            JOURNAL.warn("Chiffrement des noms interrompu pour ce tenant : {}", indisponible.getClass().getSimpleName());
        } catch (RuntimeException imprevue) {
            JOURNAL.error("Chiffrement des noms en échec pour ce tenant : {}", imprevue.getClass().getSimpleName());
        }
    }

    /** Un lot plein laisse supposer d'autres noms en clair ; un lot incomplet clôt le tenant. */
    private void chiffrerTout(LocataireId locataire) {
        int traites;
        do {
            traites = transaction.execute(etat -> chiffrement.traiter(new ChiffrerNomsEnClairCommande(locataire, lot)));
        } while (traites == lot);
    }
}
