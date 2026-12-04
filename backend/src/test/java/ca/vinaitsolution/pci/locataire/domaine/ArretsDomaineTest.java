package ca.vinaitsolution.pci.locataire.domaine;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.domaine.entite.AvisArret;
import ca.vinaitsolution.pci.locataire.domaine.exception.AvisArretDejaRetire;
import ca.vinaitsolution.pci.locataire.domaine.exception.AvisArretIntrouvable;
import ca.vinaitsolution.pci.locataire.domaine.exception.PreavisArretInsuffisant;
import ca.vinaitsolution.pci.locataire.domaine.valeur.AvisArretId;
import ca.vinaitsolution.pci.locataire.domaine.valeur.CibleAvis;
import ca.vinaitsolution.pci.locataire.domaine.valeur.ContenuAvis;
import ca.vinaitsolution.pci.locataire.domaine.valeur.MessageAvis;
import ca.vinaitsolution.pci.locataire.domaine.valeur.PeriodeArret;
import ca.vinaitsolution.pci.locataire.doublure.ArretFabrique;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

/** ST-41 : préavis de 24 h (R-1), période (R-2), message bilingue (R-3), cible (R-4), vigueur (R-5), retrait (R-6). */
class ArretsDomaineTest {

    private static final LocataireId TENANT_A = new LocataireId(UUID.fromString("00000000-0000-4000-8000-00000000000a"));
    private static final LocataireId TENANT_B = new LocataireId(UUID.fromString("00000000-0000-4000-8000-00000000000b"));
    private static final AvisArretId ID = new AvisArretId(UUID.fromString("00000000-0000-4000-8000-0000000000a1"));

    @Test
    void doitRefuserUnPreavisDeMoinsDe24Heures() {
        // Arrange
        Instant publication = ArretFabrique.DEBUT.minus(Duration.ofHours(24)).plusSeconds(1);

        // Act & Assert
        assertThatExceptionOfType(PreavisArretInsuffisant.class)
                .isThrownBy(() -> AvisArret.publier(ID, ArretFabrique.pourTous(), publication))
                .extracting(PreavisArretInsuffisant::code).isEqualTo("locataire.arret.preavis-insuffisant");
    }

    @Test
    void doitAccepterUnPreavisDeExactement24Heures() {
        // Arrange
        Instant publication = ArretFabrique.DEBUT.minus(Duration.ofHours(24));

        // Act
        AvisArret avis = AvisArret.publier(ID, ArretFabrique.pourTous(), publication);

        // Assert
        assertThat(avis.publieLe()).isEqualTo(publication);
        assertThat(avis.retireLe()).isEmpty();
        assertThat(avis.id()).isEqualTo(ID);
        assertThat(avis.contenu()).isEqualTo(ArretFabrique.pourTous());
    }

    @Test
    void doitRefuserUneFinQuiNePrecedePasLeDebut() {
        // Arrange
        Instant moment = ArretFabrique.DEBUT;

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> new PeriodeArret(moment, moment))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("fin", "locataire.arret.fin-avant-debut"));
    }

    @Test
    void doitExigerLeDebutEtLaFin() {
        // Arrange
        Instant absent = null;

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> new PeriodeArret(absent, absent))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("debut", "locataire.arret.date-obligatoire"),
                        new ErreurChamp("fin", "locataire.arret.date-obligatoire"));
    }

    @Test
    void doitExigerLaFinQuandSeulLeDebutEstSaisi() {
        // Arrange
        Instant debut = ArretFabrique.DEBUT;

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> new PeriodeArret(debut, null))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("fin", "locataire.arret.date-obligatoire"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void doitExigerLeMessageDansLesDeuxLangues(String absent) {
        // Arrange
        String anglais = absent;

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> new MessageAvis(absent, anglais))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("messageFr", "locataire.arret.message-invalide"),
                        new ErreurChamp("messageEn", "locataire.arret.message-invalide"));
    }

    @Test
    void doitRefuserUnMessageDePlusDe500Caracteres() {
        // Arrange
        String long501 = "a".repeat(501);

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> new MessageAvis("Arrêt", long501))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("messageEn", "locataire.arret.message-invalide"));
    }

    @Test
    void doitRetirerLesEspacesAutourDuMessage() {
        // Arrange
        String francais = "  " + "é".repeat(500) + "  ";

        // Act
        MessageAvis message = new MessageAvis(francais, " Update ");

        // Assert
        assertThat(message).isEqualTo(new MessageAvis("é".repeat(500), "Update"));
    }

    @Test
    void doitExigerAuMoinsUnTenantVise() {
        // Arrange
        List<LocataireId> aucun = List.of();

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> CibleAvis.designes(aucun))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("locataires", "locataire.arret.cible-vide"));
    }

    @Test
    void doitBornerLeNombreDeTenantsVises() {
        // Arrange
        List<LocataireId> trop = IntStream.rangeClosed(1, 101).mapToObj(rang -> new LocataireId(UUID.randomUUID())).toList();

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> CibleAvis.designes(trop))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("locataires", "locataire.arret.trop-de-locataires"));
    }

    @Test
    void doitIgnorerLaListeQuandTousLesTenantsSontVises() {
        // Arrange
        Set<LocataireId> designes = Set.of(TENANT_A);

        // Act
        CibleAvis cible = new CibleAvis(true, designes);

        // Assert
        assertThat(cible).isEqualTo(CibleAvis.tous());
        assertThat(cible.vise(TENANT_B)).isTrue();
    }

    @Test
    void doitNeViserQueLesTenantsDesignes() {
        // Arrange
        CibleAvis cible = CibleAvis.designes(List.of(TENANT_A));

        // Act
        boolean viseB = cible.vise(TENANT_B);

        // Assert
        assertThat(viseB).isFalse();
        assertThat(cible.vise(TENANT_A)).isTrue();
        assertThat(cible.locataires()).containsExactly(TENANT_A);
    }

    @Test
    void doitEtreEnVigueurDeLaPublicationJusquALaFin() {
        // Arrange
        AvisArret avis = AvisArret.publier(ID, ArretFabrique.pour(TENANT_A), ArretFabrique.PUBLICATION);

        // Act
        boolean aLaPublication = avis.estEnVigueurPour(TENANT_A, ArretFabrique.PUBLICATION);

        // Assert
        assertThat(aLaPublication).isTrue();
        assertThat(avis.estEnVigueurPour(TENANT_A, ArretFabrique.FIN.minusSeconds(1))).isTrue();
        assertThat(avis.estEnVigueurPour(TENANT_A, ArretFabrique.FIN)).isFalse();
        assertThat(avis.estEnVigueurPour(TENANT_A, ArretFabrique.PUBLICATION.minusSeconds(1))).isFalse();
        assertThat(avis.estEnVigueurPour(TENANT_B, ArretFabrique.PUBLICATION)).isFalse();
    }

    @Test
    void doitQuitterLeBandeauUneFoisRetire() {
        // Arrange
        AvisArret avis = AvisArret.publier(ID, ArretFabrique.pourTous(), ArretFabrique.PUBLICATION);
        Instant retrait = ArretFabrique.PUBLICATION.plusSeconds(60);

        // Act
        avis.retirer(retrait);

        // Assert
        assertThat(avis.retireLe()).contains(retrait);
        assertThat(avis.estEnVigueurPour(TENANT_A, retrait)).isFalse();
    }

    @Test
    void doitRefuserUnSecondRetrait() {
        // Arrange
        AvisArret avis = AvisArret.reconstituer(ID, ArretFabrique.pourTous(), ArretFabrique.PUBLICATION,
                Optional.of(ArretFabrique.PUBLICATION.plusSeconds(60)));

        // Act & Assert
        assertThatExceptionOfType(AvisArretDejaRetire.class).isThrownBy(() -> avis.retirer(ArretFabrique.DEBUT))
                .extracting(AvisArretDejaRetire::code).isEqualTo("locataire.arret.deja-retire");
    }

    @Test
    void doitReconstituerUnAvisSansReverifierLePreavis() {
        // Arrange
        Instant tardive = ArretFabrique.DEBUT.minusSeconds(60);

        // Act
        AvisArret avis = AvisArret.reconstituer(ID, ArretFabrique.pourTous(), tardive, Optional.empty());

        // Assert
        assertThat(avis.publieLe()).isEqualTo(tardive);
        assertThat(avis.retireLe()).isEmpty();
    }

    @Test
    void doitExigerLesComposantesDUnAvis() {
        // Arrange
        PeriodeArret periode = new PeriodeArret(ArretFabrique.DEBUT, ArretFabrique.FIN);

        // Act & Assert
        assertThatNullPointerException().isThrownBy(() -> new ContenuAvis(periode, ArretFabrique.MESSAGE, null));
    }

    @Test
    void doitSignalerUnAvisIntrouvableParUnCodeStable() {
        // Arrange
        AvisArretIntrouvable erreur = new AvisArretIntrouvable();

        // Act
        String code = erreur.code();

        // Assert
        assertThat(code).isEqualTo("locataire.arret.introuvable");
    }

    @Test
    void doitExigerLaValeurDeLIdentifiant() {
        // Arrange
        UUID absent = null;

        // Act & Assert
        assertThatNullPointerException().isThrownBy(() -> new AvisArretId(absent));
    }
}
