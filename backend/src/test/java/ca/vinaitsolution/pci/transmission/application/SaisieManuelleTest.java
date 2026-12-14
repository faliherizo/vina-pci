package ca.vinaitsolution.pci.transmission.application;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.evenement.EvenementDomaine;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.transmission.application.commande.DefinirDesignationCommande;
import ca.vinaitsolution.pci.transmission.application.commande.DistribuerTransmissionsCommande;
import ca.vinaitsolution.pci.transmission.application.commande.SaisirTransmissionCommande;
import ca.vinaitsolution.pci.transmission.application.commande.gestionnaire.DefinirDesignationGestionnaire;
import ca.vinaitsolution.pci.transmission.application.commande.gestionnaire.DistribuerTransmissionsGestionnaire;
import ca.vinaitsolution.pci.transmission.application.commande.gestionnaire.SaisirTransmissionGestionnaire;
import ca.vinaitsolution.pci.transmission.application.port.CanalTransmission;
import ca.vinaitsolution.pci.transmission.application.requete.LireDesignationRequete;
import ca.vinaitsolution.pci.transmission.application.requete.ListerTransmissionsRequete;
import ca.vinaitsolution.pci.transmission.application.requete.gestionnaire.LireDesignationGestionnaire;
import ca.vinaitsolution.pci.transmission.application.requete.gestionnaire.ListerTransmissionsGestionnaire;
import ca.vinaitsolution.pci.transmission.application.vue.DesignationVue;
import ca.vinaitsolution.pci.transmission.application.vue.TransmissionVue;
import ca.vinaitsolution.pci.transmission.domaine.entite.Transmission;
import ca.vinaitsolution.pci.transmission.domaine.exception.SaisieManuelleImpossible;
import ca.vinaitsolution.pci.transmission.domaine.valeur.StatutTransmission;
import ca.vinaitsolution.pci.transmission.doublure.CanalFixe;
import ca.vinaitsolution.pci.transmission.doublure.PatientsFixes;
import ca.vinaitsolution.pci.transmission.doublure.PorteesFixes;
import ca.vinaitsolution.pci.transmission.doublure.TransmissionFabrique;
import ca.vinaitsolution.pci.transmission.doublure.TransmissionMemoire;
import ca.vinaitsolution.pci.transmission.doublure.TransmissionMemoireDecalee;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static ca.vinaitsolution.pci.transmission.doublure.TransmissionFabrique.MAINTENANT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Déclarations SI-SPIN saisies à la main (ST-76, réponses E-115 et E-117) : désignation, distribution, saisie et file filtrée. */
class SaisieManuelleTest {

    private static final Acteur CONSEILLERE = new Acteur("conseillere-demo");

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final TransmissionMemoire memoire = new TransmissionMemoire();
    private final List<EvenementDomaine> evenements = new ArrayList<>();
    private final CanalFixe canal = CanalFixe.rendant(CanalTransmission.Issue.ACCEPTEE);

    private DistribuerTransmissionsGestionnaire distribution() {
        return new DistribuerTransmissionsGestionnaire(memoire, canal, new PatientsFixes(),
                new DistribuerTransmissionsGestionnaire.Services(TransmissionFabrique.horloge(), evenements::add, memoire));
    }

    private void designer(boolean declarationsManuelles) {
        new DefinirDesignationGestionnaire(memoire).traiter(new DefinirDesignationCommande(locataire, null, List.of(), true,
                declarationsManuelles));
    }

    private Transmission ajouter(Transmission transmission) {
        memoire.ajouter(transmission);
        return transmission;
    }

    private SaisirTransmissionGestionnaire saisie() {
        return new SaisirTransmissionGestionnaire(memoire, TransmissionFabrique.horloge());
    }

    private List<TransmissionVue> lister(String statut) {
        return new ListerTransmissionsGestionnaire(memoire, PorteesFixes.administrateur()).traiter(new ListerTransmissionsRequete(locataire,
                Optional.ofNullable(statut), Optional.empty(), new Pagination(1, 20))).elements();
    }

    @Test
    void doitRendreLeModeManuelDesigne() {
        // Arrange
        designer(true);

        // Act
        Optional<DesignationVue> vue = new LireDesignationGestionnaire(memoire).traiter(new LireDesignationRequete(locataire));

        // Assert
        assertThat(vue).hasValueSatisfying(designation -> assertThat(designation.declarationsManuelles()).isTrue());
    }

    @Test
    void doitMettreASaisirSansRienLireNiEnvoyerEnModeManuel() {
        // Arrange
        designer(true);
        ajouter(TransmissionFabrique.preparee(locataire, MAINTENANT));

        // Act
        int distribuees = distribution().traiter(new DistribuerTransmissionsCommande(locataire));

        // Assert
        assertThat(distribuees).isEqualTo(1);
        assertThat(lister(null)).singleElement().satisfies(vue -> assertThat(vue.etat().statut()).isEqualTo("A_SAISIR"));
        assertThat(canal.envois()).isEmpty();
        assertThat(evenements).isEmpty();
    }

    @Test
    void doitEnvoyerLesRenvoisAuSystemeDAdmissionMemeEnModeManuel() {
        // Arrange
        designer(true);
        ajouter(TransmissionFabrique.portagePrepare(locataire, MAINTENANT));

        // Act
        distribution().traiter(new DistribuerTransmissionsCommande(locataire));

        // Assert
        assertThat(lister(null)).singleElement().satisfies(vue -> assertThat(vue.etat().statut()).isEqualTo("TRANSMISE"));
        assertThat(canal.envois()).hasSize(1);
    }

    @Test
    void doitReprendreLesDeclarationsASaisirAuRetourDuModeAutomatique() {
        // Arrange
        designer(true);
        ajouter(TransmissionFabrique.preparee(locataire, MAINTENANT));
        distribution().traiter(new DistribuerTransmissionsCommande(locataire));
        designer(false);

        // Act
        int distribuees = distribution().traiter(new DistribuerTransmissionsCommande(locataire));

        // Assert
        assertThat(distribuees).isEqualTo(1);
        assertThat(lister(null)).singleElement().satisfies(vue -> assertThat(vue.etat().statut()).isEqualTo("TRANSMISE"));
        assertThat(canal.envois()).hasSize(1);
    }

    @Test
    void doitNeJamaisEnvoyerUneDeclarationSaisieManuellement() {
        // Arrange
        designer(true);
        Transmission transmission = ajouter(TransmissionFabrique.preparee(locataire, MAINTENANT));
        distribution().traiter(new DistribuerTransmissionsCommande(locataire));
        saisie().traiter(new SaisirTransmissionCommande(locataire, transmission.identite().id().valeur(), CONSEILLERE));
        designer(false);

        // Act
        int distribuees = distribution().traiter(new DistribuerTransmissionsCommande(locataire));

        // Assert
        assertThat(distribuees).isZero();
        assertThat(canal.envois()).isEmpty();
        assertThat(lister("SAISIE_MANUELLE")).singleElement().satisfies(vue -> assertThat(vue.etat().prochainEssai()).isEqualTo(MAINTENANT));
    }

    @Test
    void doitConserverLAuteurDeLaSaisieManuelle() {
        // Arrange
        Transmission transmission = ajouter(TransmissionFabrique.preparee(locataire, MAINTENANT));
        transmission.aSaisir(MAINTENANT);
        memoire.mettreAJour(transmission);

        // Act
        saisie().traiter(new SaisirTransmissionCommande(locataire, transmission.identite().id().valeur(), CONSEILLERE));

        // Assert
        assertThat(memoire.charger(locataire, transmission.identite().id())).hasValueSatisfying(lue -> {
            assertThat(lue.suivi().statut()).isEqualTo(StatutTransmission.SAISIE_MANUELLE);
            assertThat(lue.suivi().saisiePar()).contains(CONSEILLERE);
            assertThat(lue.suivi().transmiseLe()).contains(MAINTENANT);
        });
    }

    @Test
    void doitRefuserDeSaisirDeuxFoisLaMemeDeclaration() {
        // Arrange
        Transmission transmission = ajouter(TransmissionFabrique.preparee(locataire, MAINTENANT));
        transmission.aSaisir(MAINTENANT);
        memoire.mettreAJour(transmission);
        SaisirTransmissionCommande commande = new SaisirTransmissionCommande(locataire, transmission.identite().id().valeur(), CONSEILLERE);
        saisie().traiter(commande);

        // Act & Assert
        assertThatExceptionOfType(SaisieManuelleImpossible.class).isThrownBy(() -> saisie().traiter(commande));
    }

    @Test
    void doitRefuserUneSaisieDejaFaiteEntreLaLectureEtLEcriture() {
        // Arrange
        Transmission transmission = ajouter(TransmissionFabrique.preparee(locataire, MAINTENANT));
        transmission.aSaisir(MAINTENANT);
        memoire.mettreAJour(transmission);
        SaisirTransmissionGestionnaire concurrente = new SaisirTransmissionGestionnaire(new TransmissionMemoireDecalee(memoire),
                TransmissionFabrique.horloge());
        SaisirTransmissionCommande commande = new SaisirTransmissionCommande(locataire, transmission.identite().id().valeur(), CONSEILLERE);

        // Act & Assert
        assertThatExceptionOfType(SaisieManuelleImpossible.class).isThrownBy(() -> concurrente.traiter(commande));
    }

    @Test
    void doitTenirPourIntrouvableLaDeclarationDUnAutreTenant() {
        // Arrange
        Transmission ailleurs = ajouter(TransmissionFabrique.preparee(new LocataireId(UUID.randomUUID()), MAINTENANT));
        SaisirTransmissionCommande commande = new SaisirTransmissionCommande(locataire, ailleurs.identite().id().valeur(), CONSEILLERE);

        // Act & Assert
        assertThatExceptionOfType(RessourceIntrouvable.class).isThrownBy(() -> saisie().traiter(commande))
                .extracting(RessourceIntrouvable::code).isEqualTo(SaisirTransmissionGestionnaire.INTROUVABLE);
    }

    @Test
    void doitFiltrerLaFileSurLesDeclarationsASaisir() {
        // Arrange
        Transmission aSaisir = ajouter(TransmissionFabrique.preparee(locataire, MAINTENANT));
        aSaisir.aSaisir(MAINTENANT);
        memoire.mettreAJour(aSaisir);
        ajouter(TransmissionFabrique.preparee(locataire, MAINTENANT.minusSeconds(60)));

        // Act
        List<TransmissionVue> file = lister(" A_SAISIR ");

        // Assert
        assertThat(file).singleElement().satisfies(vue -> assertThat(vue.id()).isEqualTo(aSaisir.identite().id().valeur()));
        assertThat(lister(" ")).hasSize(2);
    }

    @ParameterizedTest
    @ValueSource(strings = {"INCONNU", "a_saisir"})
    void doitRefuserUnStatutInconnu(String statut) {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> lister(statut)).extracting(ValidationEchouee::erreurs)
                .isEqualTo(List.of(new ErreurChamp("statut", "transmission.statut-invalide")));
    }
}
