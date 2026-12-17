package ca.vinaitsolution.pci.commun.infrastructure.locataire;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.persistance.RejeuInterblocage;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.function.Supplier;

/**
 * Transaction dans la portée d'un tenant, rejouée si le moteur l'a choisie comme victime d'un interblocage (ADR 0068). Réservée aux
 * gestes qui changent les principaux de la base (comptes ODBC, ST-77) : sur SQL Server, {@code CREATE USER} et {@code DROP USER}
 * invalident le cache de sécurité, dont la mise en cohérence interblocage les sessions concurrentes sur des verrous de métadonnées
 * qu'aucun verrou applicatif ne couvre. Appelée hors de tout gestionnaire (par exemple d'un test de concurrence), elle se rejoue
 * elle-même ; sous un gestionnaire, c'est l'intercepteur de rejeu, plus extérieur, qui rejoue la commande entière.
 */
@Component
public class TransactionDuTenant {

    private final TransactionTemplate transactions;
    private final PorteeLocataire portee;
    private final RejeuInterblocage rejeu;

    public TransactionDuTenant(PlatformTransactionManager gestionnaire, PorteeLocataire portee, RejeuInterblocage rejeu) {
        this.transactions = new TransactionTemplate(gestionnaire);
        this.portee = portee;
        this.rejeu = rejeu;
    }

    public void executer(LocataireId locataire, Runnable geste) {
        obtenir(locataire, () -> {
            geste.run();
            return null;
        });
    }

    public <T> T obtenir(LocataireId locataire, Supplier<T> geste) {
        return rejeu.rejouer(() -> transactions.execute(statut -> {
            portee.appliquer(locataire);
            return geste.get();
        }));
    }
}
