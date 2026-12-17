package ca.vinaitsolution.pci.commun.infrastructure.persistance;

import ca.vinaitsolution.pci.commun.domaine.exception.ModificationConcurrente;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.TransactionExecution;
import org.springframework.transaction.TransactionExecutionListener;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Optional;
import java.util.function.LongConsumer;
import java.util.function.Supplier;

/**
 * Rejeu d'un geste dont la transaction a perdu un conflit de concurrence (ADR 0068) :
 * <ul>
 *   <li>victime d'un interblocage, choisie par le moteur ;</li>
 *   <li>violation d'unicité non traitée par l'adaptateur : deux premières écritures simultanées d'une même clé naturelle (paramètres
 *       d'un tenant, désignation d'un rôle…) lisent toutes deux « absente » puis insèrent ; au second essai, la ligne est trouvée et
 *       mise à jour, ou le contrôle métier du doublon répond comme il le doit. Un doublon que l'adaptateur traduit en exception
 *       métier n'est pas concerné : il n'est jamais rejoué ;</li>
 *   <li>version périmée (ADR 0069) : une autre écriture a modifié une ligne entre sa lecture par la tentative et son enregistrement ;
 *       la tentative suivante relit l'état à jour et le domaine décide de nouveau. Si le geste ne peut plus être rejoué, l'appelant
 *       reçoit {@link ModificationConcurrente} (409) au lieu d'une erreur technique.</li>
 * </ul>
 * La transaction perdante est annulée entière ; rejouer le geste n'est sûr que si rien d'autre n'a été validé avant elle. D'où trois
 * règles :
 * <ul>
 *   <li>le rejeu se fait à la frontière extérieure : imbriqué dans une transaction ouverte ou dans un rejeu en cours, le geste
 *       s'exécute une fois et laisse l'appelant rejouer l'ensemble (sans quoi deux rejeux imbriqués multiplieraient les
 *       tentatives) ;</li>
 *   <li>une tentative qui a déjà validé une transaction n'est jamais rejouée : un gestionnaire qui enchaîne plusieurs transactions
 *       d'adaptateur referait la première, déjà écrite ; l'interblocage remonte alors tel quel ;</li>
 *   <li>au plus {@value #TENTATIVES} tentatives, avec une attente qui croît de {@value #PAS_MS} ms.</li>
 * </ul>
 * La tentative en cours est une ressource liée au fil d'exécution, le mécanisme même des transactions Spring ; le gestionnaire de
 * transactions signale chaque validation à ce composant, écouteur déclaré à Spring Boot.
 */
@Component
public class RejeuInterblocage implements TransactionExecutionListener {

    static final int TENTATIVES = 5;
    /** Attente croissante entre deux tentatives : la session gagnante a le temps de valider et de libérer ses verrous. */
    static final long PAS_MS = 200;
    /** Clé de la ressource qui porte la tentative en cours sur le fil ; immuable, partagée par toutes les instances. */
    private static final Object EN_COURS = RejeuInterblocage.class;

    private final LongConsumer attente;

    @Autowired
    public RejeuInterblocage() {
        this(RejeuInterblocage::dormir);
    }

    /** Attente fournie par l'appelant : un test l'enregistre au lieu de dormir. */
    public RejeuInterblocage(LongConsumer attente) {
        this.attente = attente;
    }

    public <T> T rejouer(Supplier<T> geste) {
        if (TransactionSynchronizationManager.isActualTransactionActive() || TransactionSynchronizationManager.hasResource(EN_COURS)) {
            return geste.get();
        }
        for (int tentative = 1; ; tentative++) {
            Tentative courante = new Tentative();
            TransactionSynchronizationManager.bindResource(EN_COURS, courante);
            try {
                return geste.get();
            } catch (RuntimeException erreur) {
                if (tentative == TENTATIVES || courante.isValidee() || !estConflitDeConcurrence(erreur)) {
                    throw VersionPerimee.estEnCause(erreur) ? new ModificationConcurrente() : erreur;
                }
            } finally {
                TransactionSynchronizationManager.unbindResource(EN_COURS);
            }
            attente.accept(tentative * PAS_MS);
        }
    }

    static boolean estConflitDeConcurrence(RuntimeException erreur) {
        return Interblocage.estEnCause(erreur) || ViolationUnicite.estEnCause(erreur) || VersionPerimee.estEnCause(erreur);
    }

    /** Versions lues par la tentative en cours sur ce fil ; vide hors de toute frontière de rejeu. */
    static Optional<VersionsLues> versionsEnCours() {
        return TransactionSynchronizationManager.getResource(EN_COURS) instanceof Tentative courante
                ? Optional.of(courante.versions()) : Optional.empty();
    }

    /**
     * Une transaction d'écriture validée pendant une tentative la rend définitive : elle ne sera plus rejouée. Une lecture validée
     * ({@code readOnly}) n'a rien écrit et n'empêche pas le rejeu.
     */
    @Override
    public void afterCommit(TransactionExecution transaction, Throwable echec) {
        boolean ecriture = echec == null && !transaction.isReadOnly();
        if (ecriture && TransactionSynchronizationManager.getResource(EN_COURS) instanceof Tentative courante) {
            courante.valider();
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

    /** État d'une seule tentative, propre au fil qui l'exécute. */
    private static final class Tentative {

        private final VersionsLues versions = new VersionsLues();
        private boolean validee;

        VersionsLues versions() {
            return versions;
        }

        boolean isValidee() {
            return validee;
        }

        void valider() {
            validee = true;
        }
    }
}
