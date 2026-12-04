package ca.vinaitsolution.pci.mortalite.domaine;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.mortalite.domaine.entite.Deces;
import ca.vinaitsolution.pci.mortalite.domaine.exception.DecesDejaRetire;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Cause;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.DecesId;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Imputabilite;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Provenance;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Signature;
import ca.vinaitsolution.pci.mortalite.doublure.MortaliteFabrique;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Décès reçu de l'ADT et priorité sur la saisie (ST-34, R-5 à R-8, ADR 0044). */
class DecesProvenanceTest {

    private static final LocalDate SAISI = LocalDate.parse("2026-11-02");
    private static final LocalDate RECU = LocalDate.parse("2026-11-03");
    private static final Signature SICHELD = new Signature(new Acteur("hl7:SICHELD"), Instant.parse("2026-11-04T08:00:00Z"));
    private static final Optional<Cause> SEPSIS = Optional.of(new Cause("Sepsis"));

    private static Deces saisi() {
        return MortaliteFabrique.deces(new LocataireId(UUID.randomUUID()), UUID.randomUUID(), UUID.randomUUID(), SAISI);
    }

    private static Deces recu() {
        return MortaliteFabrique.recu(new LocataireId(UUID.randomUUID()), UUID.randomUUID(), UUID.randomUUID(), RECU);
    }

    @Test
    void doitRecevoirUnDecesDeLInterface() {
        // Act
        Deces deces = recu();

        // Assert
        assertThat(deces.constat().imputabilite()).isEqualTo(Imputabilite.INDETERMINEE);
        assertThat(deces.constat().cause()).isEmpty();
        assertThat(deces.origine()).isEqualTo(new Deces.Origine(Provenance.INTERFACE, Optional.empty(), Optional.empty()));
        assertThat(deces.declaration()).isEqualTo(MortaliteFabrique.CLINIBASE);
        assertThat(deces.modification()).isEmpty();
    }

    @Test
    void doitTracerUneCauseRecueALaCreation() {
        // Arrange
        Deces.Identite identite = new Deces.Identite(new DecesId(UUID.randomUUID()), new LocataireId(UUID.randomUUID()),
                new PatientRef(UUID.randomUUID()));
        Deces.Reception reception = new Deces.Reception(new InstallationRef(UUID.randomUUID()), RECU, SEPSIS);

        // Act
        Deces deces = Deces.recevoir(identite, reception, MortaliteFabrique.CLINIBASE);

        // Assert
        assertThat(deces.constat().cause()).isEqualTo(SEPSIS);
        assertThat(deces.origine().cause()).contains(Provenance.INTERFACE);
    }

    @Test
    void doitTracerLaSaisieALaDeclaration() {
        // Act
        Deces deces = saisi();

        // Assert
        assertThat(deces.origine()).isEqualTo(new Deces.Origine(Provenance.SAISIE, Optional.of(Provenance.SAISIE), Optional.empty()));
    }

    @Test
    void doitConserverLaDateSaisieRemplaceeParLADT() {
        // Arrange
        Deces deces = saisi();

        // Act
        boolean estModifie = deces.recevoirDeNouveau(RECU, Optional.empty(), SICHELD);

        // Assert
        assertThat(estModifie).isTrue();
        assertThat(deces.constat().date()).isEqualTo(RECU);
        assertThat(deces.origine()).isEqualTo(new Deces.Origine(Provenance.INTERFACE, Optional.of(Provenance.SAISIE), Optional.of(SAISI)));
        assertThat(deces.constat().cause()).contains(MortaliteFabrique.CAUSE);
        assertThat(deces.modification()).contains(SICHELD);
    }

    @Test
    void doitConfirmerUneDateSaisieIdentique() {
        // Arrange
        Deces deces = saisi();

        // Act
        boolean estModifie = deces.recevoirDeNouveau(SAISI, Optional.empty(), SICHELD);

        // Assert
        assertThat(estModifie).isTrue();
        assertThat(deces.origine()).isEqualTo(new Deces.Origine(Provenance.INTERFACE, Optional.of(Provenance.SAISIE), Optional.empty()));
    }

    @Test
    void doitEtreSansEffetSurUnMessageIdentique() {
        // Arrange
        Deces deces = recu();

        // Act
        boolean estModifie = deces.recevoirDeNouveau(RECU, Optional.empty(), SICHELD);

        // Assert
        assertThat(estModifie).isFalse();
        assertThat(deces.modification()).isEmpty();
    }

    @Test
    void doitRemplacerUneDateRecueParLaPlusRecenteSansLaTracerCommeSaisie() {
        // Arrange
        Deces deces = recu();

        // Act
        boolean estModifie = deces.recevoirDeNouveau(SAISI, Optional.empty(), SICHELD);

        // Assert
        assertThat(estModifie).isTrue();
        assertThat(deces.constat().date()).isEqualTo(SAISI);
        assertThat(deces.origine().dateSaisieRemplacee()).isEmpty();
    }

    @Test
    void doitGarderLaDateSaisieRemplaceeAUneReceptionSuivante() {
        // Arrange
        Deces deces = saisi();
        deces.recevoirDeNouveau(RECU, Optional.empty(), SICHELD);

        // Act
        deces.recevoirDeNouveau(RECU.plusDays(1), Optional.empty(), SICHELD);

        // Assert
        assertThat(deces.origine().dateSaisieRemplacee()).contains(SAISI);
    }

    @Test
    void doitCompleterUneCauseAbsenteParLaCauseRecue() {
        // Arrange
        Deces deces = recu();

        // Act
        boolean estModifie = deces.recevoirDeNouveau(RECU, SEPSIS, SICHELD);

        // Assert
        assertThat(estModifie).isTrue();
        assertThat(deces.constat().cause()).isEqualTo(SEPSIS);
        assertThat(deces.origine().cause()).contains(Provenance.INTERFACE);
    }

    @Test
    void doitIgnorerUneCauseRecueIdentique() {
        // Arrange
        Deces deces = recu();
        deces.recevoirDeNouveau(RECU, SEPSIS, SICHELD);

        // Act
        boolean estModifie = deces.recevoirDeNouveau(RECU, Optional.of(new Cause("Sepsis")), SICHELD);

        // Assert
        assertThat(estModifie).isFalse();
    }

    @Test
    void doitGarderLaCauseSaisieMalgreUneCauseRecue() {
        // Arrange
        Deces deces = saisi();

        // Act
        boolean estModifie = deces.recevoirDeNouveau(SAISI, SEPSIS, SICHELD);

        // Assert
        assertThat(estModifie).isTrue();
        assertThat(deces.constat().cause()).contains(MortaliteFabrique.CAUSE);
        assertThat(deces.origine().cause()).contains(Provenance.SAISIE);
    }

    @Test
    void doitCompleterLaCauseEtLImputabiliteSansChangerLaDate() {
        // Arrange
        Deces deces = recu();

        // Act
        deces.completer(new Cause("Pneumonie"), Imputabilite.ATTRIBUABLE, MortaliteFabrique.CONSEILLERE);

        // Assert
        assertThat(deces.constat()).isEqualTo(new Deces.Constat(deces.constat().installation(), RECU, Optional.of(new Cause("Pneumonie")),
                Imputabilite.ATTRIBUABLE));
        assertThat(deces.origine()).isEqualTo(new Deces.Origine(Provenance.INTERFACE, Optional.of(Provenance.SAISIE), Optional.empty()));
        assertThat(deces.modification()).contains(MortaliteFabrique.CONSEILLERE);
    }

    @Test
    void doitRefuserDeCompleterUnDecesRetire() {
        // Arrange
        Deces deces = recu();
        deces.retirer(MortaliteFabrique.CONSEILLERE);

        // Act & Assert
        assertThatThrownBy(() -> deces.completer(MortaliteFabrique.CAUSE, Imputabilite.ATTRIBUABLE, MortaliteFabrique.CONSEILLERE))
                .isInstanceOf(DecesDejaRetire.class);
    }

    @Test
    void doitRefuserDeRecevoirDeNouveauUnDecesRetire() {
        // Arrange
        Deces deces = recu();
        deces.retirer(MortaliteFabrique.CONSEILLERE);

        // Act & Assert
        assertThatThrownBy(() -> deces.recevoirDeNouveau(RECU, Optional.empty(), SICHELD)).isInstanceOf(DecesDejaRetire.class);
    }
}
