package ca.vinaitsolution.pci.commun.infrastructure.persistance;

import ca.vinaitsolution.pci.commun.domaine.exception.ModificationConcurrente;
import org.junit.jupiter.api.Test;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * ADR 0068 : un geste victime d'un interblocage, ou perdant d'une première écriture simultanée (violation d'unicité), est rejoué
 * à sa frontière extérieure, au plus {@value RejeuInterblocage#TENTATIVES} fois, tant qu'aucune transaction d'écriture de la
 * tentative n'a été validée ; toute autre erreur ne l'est jamais.
 */
class RejeuInterblocageTest {

    private final List<Long> attentes = new ArrayList<>();
    private final RejeuInterblocage rejeu = new RejeuInterblocage(attentes::add);
    private final TransactionsFactices gestionnaire = new TransactionsFactices(rejeu);
    private final TransactionTemplate ecriture = new TransactionTemplate(gestionnaire);
    private final TransactionTemplate lectureSeule = lectureSeule(gestionnaire);

    @Test
    void doitRejouerLaVictimeDUnInterblocage() {
        // Arrange
        AtomicInteger essais = new AtomicInteger();

        // Act
        String resultat = rejeu.rejouer(() -> victimeUneFois(essais));

        // Assert
        assertThat(resultat).isEqualTo("fait");
        assertThat(essais).hasValue(2);
        assertThat(attentes).containsExactly(200L);
    }

    @Test
    void doitAbandonnerApresLeNombreDeTentativesEnAttendantDePlusEnPlus() {
        // Arrange
        AtomicInteger essais = new AtomicInteger();

        // Act
        Throwable erreur = catchThrowable(() -> rejeu.rejouer(() -> toujoursVictime(essais)));

        // Assert
        assertThat(erreur).hasRootCauseInstanceOf(SQLException.class);
        assertThat(essais).hasValue(RejeuInterblocage.TENTATIVES);
        assertThat(attentes).containsExactly(200L, 400L, 600L, 800L);
    }

    /** Deux premières écritures simultanées d'une même clé naturelle sur SQL Server : clé primaire (2627) violée par la perdante. */
    @Test
    void doitRejouerLaPerdanteDUnePremiereEcritureSimultaneeSurSqlServer() {
        // Arrange
        AtomicInteger essais = new AtomicInteger();
        RuntimeException doublon = new DataIntegrityViolationException("doublon", new SQLException("duplicate key", "23000", 2627));

        // Act
        String resultat = rejeu.rejouer(() -> perdanteUneFois(essais, doublon));

        // Assert
        assertThat(resultat).isEqualTo("fait");
        assertThat(essais).hasValue(2);
    }

    /** La même course sur PostgreSQL : état SQL 23505. */
    @Test
    void doitRejouerLaPerdanteDUnePremiereEcritureSimultaneeSurPostgresql() {
        // Arrange
        AtomicInteger essais = new AtomicInteger();
        RuntimeException doublon = new DataIntegrityViolationException("doublon", new SQLException("duplicate key", "23505"));

        // Act
        String resultat = rejeu.rejouer(() -> perdanteUneFois(essais, doublon));

        // Assert
        assertThat(resultat).isEqualTo("fait");
        assertThat(essais).hasValue(2);
    }

    /** Une autre violation d'intégrité (clé étrangère, 547 sur SQL Server) n'est pas un conflit de concurrence. */
    @Test
    void doitRejouerLaPerdanteDUneEcritureSurUneVersionPerimee() {
        // Arrange
        AtomicInteger essais = new AtomicInteger();
        RuntimeException perimee = new ObjectOptimisticLockingFailureException("PrecautionJpa", "id");

        // Act
        String resultat = rejeu.rejouer(() -> perdanteUneFois(essais, perimee));

        // Assert
        assertThat(resultat).isEqualTo("fait");
        assertThat(essais).hasValue(2);
    }

    @Test
    void doitRepondreParUnConflitQuandUneVersionResteToujoursPerimee() {
        // Arrange
        AtomicInteger essais = new AtomicInteger();

        // Act
        Throwable erreur = catchThrowable(() -> rejeu.rejouer(() -> toujoursPerimee(essais)));

        // Assert
        assertThat(erreur).isInstanceOf(ModificationConcurrente.class);
        assertThat(essais).hasValue(RejeuInterblocage.TENTATIVES);
    }

    @Test
    void doitRepondreParUnConflitQuandUneVersionPerimeeSuitUneEcritureValidee() {
        // Arrange
        AtomicInteger essais = new AtomicInteger();

        // Act
        Throwable erreur = catchThrowable(() -> rejeu.rejouer(() -> {
            ecriture.executeWithoutResult(statut -> essais.incrementAndGet());
            return ecriture.execute(statut -> toujoursPerimee(essais));
        }));

        // Assert
        assertThat(erreur).isInstanceOf(ModificationConcurrente.class);
        assertThat(essais).hasValue(2);
    }

    @Test
    void doitOffrirDesVersionsLuesPropresAChaqueTentative() {
        // Arrange
        List<VersionsLues> vues = new ArrayList<>();

        // Act
        rejeu.rejouer(() -> noterPuisPerdreUneFois(vues));

        // Assert
        assertThat(vues).hasSize(2).doesNotHaveDuplicates();
        assertThat(vues.getLast().lue(LIGNE)).isEmpty();
        assertThat(RejeuInterblocage.versionsEnCours()).isEmpty();
    }

    @Test
    void doitPropagerUneAutreViolationDIntegriteSansLaRejouer() {
        // Arrange
        AtomicInteger essais = new AtomicInteger();
        RuntimeException etrangere = new DataIntegrityViolationException("référence", new SQLException("foreign key", "23000", 547));

        // Act
        Throwable erreur = catchThrowable(() -> rejeu.rejouer(() -> perdanteUneFois(essais, etrangere)));

        // Assert
        assertThat(erreur).isSameAs(etrangere);
        assertThat(essais).hasValue(1);
    }

    @Test
    void doitPropagerUneAutreErreurSansLaRejouer() {
        // Arrange
        AtomicInteger essais = new AtomicInteger();

        // Act
        Throwable erreur = catchThrowable(() -> rejeu.rejouer(() -> {
            essais.incrementAndGet();
            throw new IllegalArgumentException("refus métier");
        }));

        // Assert
        assertThat(erreur).isInstanceOf(IllegalArgumentException.class);
        assertThat(essais).hasValue(1);
        assertThat(attentes).isEmpty();
    }

    @Test
    void doitLaisserLaTransactionAppelanteRejouerUnGesteQuiSyJoint() {
        // Arrange
        AtomicInteger essais = new AtomicInteger();

        // Act
        Throwable erreur = catchThrowable(() -> rejeu.rejouer(() -> ecriture.execute(
                statut -> rejeu.rejouer(() -> toujoursVictime(essais)))));

        // Assert
        assertThat(erreur).hasRootCauseInstanceOf(SQLException.class);
        assertThat(essais).hasValue(RejeuInterblocage.TENTATIVES);
    }

    @Test
    void doitLaisserLeRejeuExterieurSeulRejouerUnRejeuImbrique() {
        // Arrange
        AtomicInteger essais = new AtomicInteger();

        // Act
        Throwable erreur = catchThrowable(() -> rejeu.rejouer(() -> rejeu.rejouer(() -> toujoursVictime(essais))));

        // Assert
        assertThat(erreur).hasRootCauseInstanceOf(SQLException.class);
        assertThat(essais).hasValue(RejeuInterblocage.TENTATIVES);
        assertThat(TransactionSynchronizationManager.getResourceMap()).isEmpty();
    }

    @Test
    void doitNeJamaisRejouerUneTentativeQuiADejaValideUneEcriture() {
        // Arrange
        AtomicInteger essais = new AtomicInteger();

        // Act
        Throwable erreur = catchThrowable(() -> rejeu.rejouer(() -> {
            ecriture.executeWithoutResult(statut -> essais.incrementAndGet());
            return ecriture.execute(statut -> toujoursVictime(essais));
        }));

        // Assert
        assertThat(erreur).hasRootCauseInstanceOf(SQLException.class);
        assertThat(essais).hasValue(2);
        assertThat(attentes).isEmpty();
    }

    @Test
    void doitRejouerMalgreUneLectureValideeAvantLInterblocage() {
        // Arrange
        AtomicInteger lectures = new AtomicInteger();
        AtomicInteger essais = new AtomicInteger();

        // Act
        String resultat = rejeu.rejouer(() -> {
            lectureSeule.executeWithoutResult(statut -> lectures.incrementAndGet());
            return ecriture.execute(statut -> victimeUneFois(essais));
        });

        // Assert
        assertThat(resultat).isEqualTo("fait");
        assertThat(lectures).hasValue(2);
        assertThat(essais).hasValue(2);
    }

    @Test
    void doitRejouerUneEcritureDontLaValidationEstLaVictime() {
        // Arrange
        gestionnaire.echouerALaProchaineValidation();

        // Act
        String resultat = rejeu.rejouer(() -> ecriture.execute(statut -> "fait"));

        // Assert
        assertThat(resultat).isEqualTo("fait");
        assertThat(gestionnaire.validations()).isEqualTo(2);
        assertThat(attentes).containsExactly(200L);
    }

    @Test
    void doitIgnorerUneValidationHorsDeToutRejeu() {
        // Act
        String resultat = ecriture.execute(statut -> "fait");

        // Assert
        assertThat(resultat).isEqualTo("fait");
        assertThat(TransactionSynchronizationManager.getResourceMap()).isEmpty();
    }

    @Test
    void doitAttendreReellementPuisSInterrompreSansPerdreLaDemande() {
        // Arrange
        RejeuInterblocage reel = new RejeuInterblocage();
        Thread.currentThread().interrupt();

        // Act
        Throwable erreur = catchThrowable(() -> reel.rejouer(() -> toujoursVictime(new AtomicInteger())));

        // Assert
        assertThat(erreur).isInstanceOf(IllegalStateException.class).hasCauseInstanceOf(InterruptedException.class);
        assertThat(Thread.interrupted()).isTrue();
    }

    private static String victimeUneFois(AtomicInteger essais) {
        if (essais.incrementAndGet() == 1) {
            throw interblocage();
        }
        return "fait";
    }

    private static String perdanteUneFois(AtomicInteger essais, RuntimeException erreur) {
        if (essais.incrementAndGet() == 1) {
            throw erreur;
        }
        return "fait";
    }

    private static final VersionsLues.Ligne LIGNE = new VersionsLues.Ligne("PrecautionJpa", "p-1");

    private static String toujoursPerimee(AtomicInteger essais) {
        essais.incrementAndGet();
        throw new ObjectOptimisticLockingFailureException("PrecautionJpa", "id");
    }

    private static String noterPuisPerdreUneFois(List<VersionsLues> vues) {
        VersionsLues courantes = RejeuInterblocage.versionsEnCours().orElseThrow();
        vues.add(courantes);
        if (vues.size() == 1) {
            courantes.noterLecture(LIGNE, 3L);
            throw new ObjectOptimisticLockingFailureException("PrecautionJpa", "id");
        }
        return "fait";
    }

    private static String toujoursVictime(AtomicInteger essais) {
        essais.incrementAndGet();
        throw interblocage();
    }

    private static RuntimeException interblocage() {
        return new CannotAcquireLockException("victime", new SQLException("deadlock victim", "40001", 1205));
    }

    private static TransactionTemplate lectureSeule(AbstractPlatformTransactionManager gestionnaire) {
        TransactionTemplate lecture = new TransactionTemplate(gestionnaire);
        lecture.setReadOnly(true);
        return lecture;
    }

    /** Gestionnaire sans base, qui signale ses validations à l'écouteur comme le fait celui de Spring Boot. */
    private static final class TransactionsFactices extends AbstractPlatformTransactionManager {

        private boolean echecALaProchaineValidation;
        private int validations;

        TransactionsFactices(RejeuInterblocage ecouteur) {
            addListener(ecouteur);
        }

        void echouerALaProchaineValidation() {
            echecALaProchaineValidation = true;
        }

        int validations() {
            return validations;
        }

        @Override
        protected Object doGetTransaction() {
            return new Object();
        }

        @Override
        protected void doBegin(Object transaction, TransactionDefinition definition) {
            // Aucune ressource : seules comptent les synchronisations et les écouteurs du gestionnaire abstrait.
        }

        @Override
        protected void doCommit(DefaultTransactionStatus statut) {
            validations++;
            if (echecALaProchaineValidation) {
                echecALaProchaineValidation = false;
                throw interblocage();
            }
        }

        @Override
        protected void doRollback(DefaultTransactionStatus statut) {
            // Rien à annuler.
        }
    }
}
