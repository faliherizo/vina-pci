package ca.vinaitsolution.pci.commun.infrastructure.locataire;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.persistance.Interblocage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.function.LongConsumer;
import java.util.function.Supplier;

/**
 * Transaction dans la portée d'un tenant, rejouée si le moteur l'a choisie comme victime d'un interblocage. Réservée aux gestes
 * qui changent les principaux de la base (comptes ODBC, ST-77) : sur SQL Server, {@code CREATE USER} et {@code DROP USER} invalident
 * le cache de sécurité, dont la mise en cohérence interblocage les sessions concurrentes sur des verrous de métadonnées qu'aucun verrou
 * applicatif ne couvre. Rejouer n'est sûr qu'à la frontière de la transaction : imbriquée dans une transaction appelante, la victime
 * l'a déjà condamnée, et le geste ne s'exécute qu'une fois. Entre deux tentatives, l'attente croît de {@value #PAS_MS} ms.
 */
@Component
public class TransactionDuTenant {

    static final int TENTATIVES = 5;
    /** Attente croissante entre deux tentatives : la session gagnante a le temps de valider et de libérer ses verrous. */
    static final long PAS_MS = 200;

    private final TransactionTemplate transactions;
    private final PorteeLocataire portee;
    private final LongConsumer attente;

    @Autowired
    public TransactionDuTenant(PlatformTransactionManager gestionnaire, PorteeLocataire portee) {
        this(gestionnaire, portee, TransactionDuTenant::dormir);
    }

    TransactionDuTenant(PlatformTransactionManager gestionnaire, PorteeLocataire portee, LongConsumer attente) {
        this.transactions = new TransactionTemplate(gestionnaire);
        this.portee = portee;
        this.attente = attente;
    }

    public void executer(LocataireId locataire, Runnable geste) {
        obtenir(locataire, () -> {
            geste.run();
            return null;
        });
    }

    public <T> T obtenir(LocataireId locataire, Supplier<T> geste) {
        boolean frontiere = !TransactionSynchronizationManager.isActualTransactionActive();
        for (int tentative = 1; ; tentative++) {
            try {
                return transactions.execute(statut -> {
                    portee.appliquer(locataire);
                    return geste.get();
                });
            } catch (RuntimeException erreur) {
                if (!frontiere || tentative == TENTATIVES || !Interblocage.estEnCause(erreur)) {
                    throw erreur;
                }
                attente.accept(tentative * PAS_MS);
            }
        }
    }

    private static void dormir(long millisecondes) {
        try {
            Thread.sleep(millisecondes);
        } catch (InterruptedException interruption) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Rejeu interrompu", interruption);
        }
    }
}
