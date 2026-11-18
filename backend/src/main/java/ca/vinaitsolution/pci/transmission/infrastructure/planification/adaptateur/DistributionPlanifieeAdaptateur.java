package ca.vinaitsolution.pci.transmission.infrastructure.planification.adaptateur;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.journal.ContexteJournal;
import ca.vinaitsolution.pci.locataire.application.port.RepertoireLocatairesActifs;
import ca.vinaitsolution.pci.transmission.application.commande.DistribuerTransmissionsCommande;
import ca.vinaitsolution.pci.transmission.application.commande.gestionnaire.DistribuerTransmissionsGestionnaire;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.UUID;

/**
 * Distribution périodique (ST-07 a, règle 3) : un lot par tenant actif, toutes pages du registre, chacun dans sa transaction ; un
 * tenant en échec est journalisé et n'empêche pas de servir les suivants (MT-02 bis).
 */
public class DistributionPlanifieeAdaptateur {

    private static final Logger JOURNAL = LoggerFactory.getLogger(DistributionPlanifieeAdaptateur.class);

    private final RepertoireLocatairesActifs locataires;
    private final DistribuerTransmissionsGestionnaire distribution;
    private final TransactionTemplate transaction;

    public DistributionPlanifieeAdaptateur(RepertoireLocatairesActifs locataires, DistribuerTransmissionsGestionnaire distribution,
                                           TransactionTemplate transaction) {
        this.locataires = locataires;
        this.distribution = distribution;
        this.transaction = transaction;
    }

    public void distribuer() {
        try (ContexteJournal.Portee portee = ContexteJournal.passage("transmission.distribution")) {
            Page<String> page = locataires.actifs(new Pagination(1, Pagination.TAILLE_MAXIMALE));
            page.elements().forEach(this::servir);
            for (int numero = 2; numero <= page.totalPages(); numero++) {
                locataires.actifs(new Pagination(numero, Pagination.TAILLE_MAXIMALE)).elements().forEach(this::servir);
            }
        }
    }

    /** Le tenant servi reste dans le contexte du journal jusqu'à la fin, erreur comprise (les ressources ferment avant un catch). */
    private void servir(String locataire) {
        try (ContexteJournal.Portee portee = ContexteJournal.locataire(locataire)) {
            servirSansInterrompre(locataire);
        }
    }

    private void servirSansInterrompre(String locataire) {
        try {
            transaction.executeWithoutResult(etat -> distribution.traiter(new DistribuerTransmissionsCommande(new LocataireId(UUID.fromString(locataire)))));
        } catch (DataAccessException indisponible) {
            JOURNAL.warn("Distribution interrompue pour ce tenant : {}", indisponible.getClass().getSimpleName());
        } catch (RuntimeException imprevue) {
            JOURNAL.error("Distribution en échec pour ce tenant", imprevue);
        }
    }
}
