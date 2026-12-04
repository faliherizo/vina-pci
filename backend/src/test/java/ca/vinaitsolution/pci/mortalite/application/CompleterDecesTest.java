package ca.vinaitsolution.pci.mortalite.application;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.mortalite.application.commande.CompleterDecesCommande;
import ca.vinaitsolution.pci.mortalite.application.commande.gestionnaire.CompleterDecesGestionnaire;
import ca.vinaitsolution.pci.mortalite.application.validator.ConstatDecesValidation;
import ca.vinaitsolution.pci.mortalite.domaine.entite.Deces;
import ca.vinaitsolution.pci.mortalite.domaine.exception.DecesDejaRetire;
import ca.vinaitsolution.pci.mortalite.domaine.exception.DecesIntrouvable;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Cause;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Imputabilite;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Provenance;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Signature;
import ca.vinaitsolution.pci.mortalite.doublure.DecesMemoire;
import ca.vinaitsolution.pci.mortalite.doublure.MortaliteFabrique;
import ca.vinaitsolution.pci.surveillance.doublure.VoisinsCasFixes;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Complément de la cause et de l'imputabilité d'un décès (ST-34 : R-8, CA-4 ; ADR 0044). */
class CompleterDecesTest {

    private static final Acteur CONSEILLERE = new Acteur("conseillere-1");
    private static final LocalDate RECU = LocalDate.parse("2026-11-01");

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final DecesMemoire memoire = new DecesMemoire();
    private final VoisinsCasFixes voisins = new VoisinsCasFixes();
    private final CompleterDecesGestionnaire complement = new CompleterDecesGestionnaire(memoire, voisins, new HorlogeMortalite());
    private final UUID patient = UUID.randomUUID();
    private final UUID hull = UUID.randomUUID();
    private final Deces recu = MortaliteFabrique.recu(locataire, patient, hull, RECU);

    private CompleterDecesCommande commande(UUID cible, Optional<String> cause, Optional<String> imputabilite) {
        return new CompleterDecesCommande(locataire, new CompleterDecesCommande.Cible(cible, recu.id().valeur()),
                new CompleterDecesCommande.Saisie(cause, imputabilite), CONSEILLERE);
    }

    @Test
    void doitCompleterLaCauseEtLImputabiliteDUnDecesRecu() {
        // Arrange
        memoire.ajouter(recu);
        CompleterDecesCommande commande = commande(patient, Optional.of(" Pneumonie "), Optional.of("ATTRIBUABLE"));

        // Act
        complement.traiter(commande);

        // Assert
        assertThat(recu.constat().cause()).contains(new Cause("Pneumonie"));
        assertThat(recu.constat().imputabilite()).isEqualTo(Imputabilite.ATTRIBUABLE);
        assertThat(recu.constat().date()).isEqualTo(RECU);
        assertThat(recu.origine().cause()).contains(Provenance.SAISIE);
        assertThat(recu.modification()).contains(new Signature(CONSEILLERE, MortaliteFabrique.MAINTENANT));
    }

    @Test
    void doitSignalerToutesLesErreursDuComplementEnsemble() {
        // Arrange
        memoire.ajouter(recu);
        CompleterDecesCommande vide = commande(patient, Optional.of("  "), Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> complement.traiter(vide)).isInstanceOfSatisfying(ValidationEchouee.class, erreur ->
                assertThat(erreur.erreurs()).containsExactly(new ErreurChamp("cause", Cause.REQUISE),
                        new ErreurChamp("imputabilite", ConstatDecesValidation.IMPUTABILITE_REQUISE)));
    }

    @Test
    void doitRefuserUneCauseTropLongueEtUneImputabiliteInconnue() {
        // Arrange
        memoire.ajouter(recu);
        CompleterDecesCommande invalide = commande(patient, Optional.of("x".repeat(251)), Optional.of("PROBABLE"));

        // Act & Assert
        assertThatThrownBy(() -> complement.traiter(invalide)).isInstanceOfSatisfying(ValidationEchouee.class, erreur ->
                assertThat(erreur.erreurs()).extracting(ErreurChamp::code).containsExactly(Cause.TROP_LONGUE,
                        ConstatDecesValidation.IMPUTABILITE_INCONNUE));
    }

    @Test
    void doitTraiterCommeIntrouvableLeDecesDUnAutrePatient() {
        // Arrange
        memoire.ajouter(recu);
        CompleterDecesCommande autrePatient = commande(UUID.randomUUID(), Optional.of("Pneumonie"), Optional.of("ATTRIBUABLE"));

        // Act & Assert
        assertThatThrownBy(() -> complement.traiter(autrePatient)).isInstanceOf(DecesIntrouvable.class);
    }

    @Test
    void doitRefuserLeComplementHorsPortee() {
        // Arrange
        memoire.ajouter(recu);
        voisins.limiterA(Set.of(UUID.randomUUID()));
        CompleterDecesCommande horsPortee = commande(patient, Optional.of("Pneumonie"), Optional.of("ATTRIBUABLE"));

        // Act & Assert
        assertThatThrownBy(() -> complement.traiter(horsPortee)).isInstanceOf(DecesIntrouvable.class);
    }

    @Test
    void doitRefuserDeCompleterUnDecesRetire() {
        // Arrange
        recu.retirer(MortaliteFabrique.CONSEILLERE);
        memoire.ajouter(recu);
        CompleterDecesCommande retire = commande(patient, Optional.of("Pneumonie"), Optional.of("ATTRIBUABLE"));

        // Act & Assert
        assertThatThrownBy(() -> complement.traiter(retire)).isInstanceOf(DecesDejaRetire.class);
    }
}
