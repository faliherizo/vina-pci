package ca.vinaitsolution.pci.analytique.application;

import ca.vinaitsolution.pci.analytique.application.commande.CreerIndicateurCommande;
import ca.vinaitsolution.pci.analytique.application.commande.ReviserIndicateurCommande;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.ValeursAnalytiqueGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerIndicateurRequete;
import ca.vinaitsolution.pci.analytique.application.requete.LireParametresAnalytiqueRequete;
import ca.vinaitsolution.pci.analytique.application.requete.ListerIndicateursRequete;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.LireParametresAnalytiqueGestionnaire;
import ca.vinaitsolution.pci.analytique.application.vue.ParametresAnalytiqueVue;
import ca.vinaitsolution.pci.analytique.application.vue.ResultatIndicateurVue;
import ca.vinaitsolution.pci.analytique.application.vue.SaisieFormuleVue;
import ca.vinaitsolution.pci.analytique.application.vue.SaisieIndicateurVue;
import ca.vinaitsolution.pci.analytique.domaine.entite.Indicateur;
import ca.vinaitsolution.pci.analytique.domaine.exception.CodeDejaUtilise;
import ca.vinaitsolution.pci.analytique.domaine.exception.IndicateurIntrouvable;
import ca.vinaitsolution.pci.analytique.domaine.exception.IndicateursTropNombreux;
import ca.vinaitsolution.pci.analytique.domaine.exception.InstallationIntrouvable;
import ca.vinaitsolution.pci.analytique.domaine.port.IndicateurRepository;
import ca.vinaitsolution.pci.analytique.domaine.valeur.CodeIndicateur;
import ca.vinaitsolution.pci.analytique.domaine.valeur.IndicateurId;
import ca.vinaitsolution.pci.analytique.doublure.AnalytiqueFabrique;
import ca.vinaitsolution.pci.analytique.doublure.VoisinsAnalytiqueFixes;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.doublure.ExpositionsFixes;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CasListeVue;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Indicateurs (ST-08) : création et révision (règle 5, CA-5), liste, paramètres, calcul d'un résultat (CA-1) dans la portée. */
class IndicateursAnalytiqueTest {

    private static final Acteur CONSEILLERE = new Acteur("conseillere-1");
    private static final Optional<LocalDate> DEBUT = Optional.of(LocalDate.parse("2026-03-01"));
    private static final Optional<LocalDate> FIN = Optional.of(LocalDate.parse("2026-03-31"));

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final MontageAnalytique montage = new MontageAnalytique();

    @Test
    void doitCreerUnIndicateurEnVersionUnSigneParSonAuteur() {
        // Act
        IndicateurId id = creer("sarm-1000", montage.formule());

        // Assert
        assertThat(montage.memoire.charger(locataire, id)).get().satisfies(indicateur -> {
            assertThat(indicateur.suivi().version()).isEqualTo(1);
            assertThat(indicateur.suivi().signature().auteur()).isEqualTo(CONSEILLERE);
            assertThat(indicateur.suivi().signature().le()).isEqualTo(AnalytiqueFabrique.LE);
            assertThat(indicateur.formule().multiplicateur()).isEqualTo(1000);
        });
    }

    @Test
    void doitCreerUnIndicateurSurUnTypeDExpositionEnVigueur() {
        // Arrange
        SaisieFormuleVue formule = new SaisieFormuleVue(Optional.of(montage.programme), Set.of(), Optional.of("EXPOSITION"),
                Optional.of(montage.ventilateur), Optional.of(1000));

        // Act
        IndicateurId id = creer("pav-1000", formule);

        // Assert
        assertThat(montage.liste().traiter(new ListerIndicateursRequete(locataire))).singleElement().satisfies(vue -> {
            assertThat(vue.id()).isEqualTo(id.valeur());
            assertThat(vue.formule().denominateur()).isEqualTo("EXPOSITION");
            assertThat(vue.formule().typeExpositionId()).contains(montage.ventilateur);
            assertThat(vue.formule().etats()).isEmpty();
        });
    }

    @Test
    void doitSignalerToutesLesErreursDeSaisieEnsemble() {
        // Arrange
        SaisieFormuleVue formule = new SaisieFormuleVue(Optional.of(montage.echu), Set.of(UUID.randomUUID()), Optional.of("HEURES"),
                Optional.empty(), Optional.of(0));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> montage.creation(montage.memoire).traiter(
                        new CreerIndicateurCommande(locataire, new SaisieIndicateurVue(Optional.of("SARM"), Map.of("fr-CA", " "), formule),
                                CONSEILLERE)))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("code", "analytique.indicateur.code-invalide"),
                        new ErreurChamp("libelles", "analytique.indicateur.libelle-requis"),
                        new ErreurChamp("programmeId", "analytique.formule.programme-inconnu"),
                        new ErreurChamp("etats", "analytique.formule.etat-inconnu"),
                        new ErreurChamp("denominateur", "analytique.formule.denominateur-inconnu"),
                        new ErreurChamp("multiplicateur", "analytique.formule.multiplicateur-invalide"));
    }

    @Test
    void doitExigerUnTypeDExpositionEnVigueurEtUneSaisieComplete() {
        // Arrange
        SaisieFormuleVue formule = new SaisieFormuleVue(Optional.empty(), Set.of(), Optional.of("EXPOSITION"), Optional.of(UUID.randomUUID()),
                Optional.empty());

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> montage.creation(montage.memoire).traiter(
                        new CreerIndicateurCommande(locataire, new SaisieIndicateurVue(Optional.empty(), Map.of(), formule), CONSEILLERE)))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("code", "analytique.indicateur.code-invalide"),
                        new ErreurChamp("libelles", "analytique.indicateur.libelle-requis"),
                        new ErreurChamp("programmeId", "analytique.formule.programme-inconnu"),
                        new ErreurChamp("typeExpositionId", "analytique.formule.type-inconnu"),
                        new ErreurChamp("multiplicateur", "analytique.formule.multiplicateur-invalide"));
    }

    @Test
    void doitRefuserUnCodeDejaUtiliseDansLeTenant() {
        // Arrange
        creer("sarm-1000", montage.formule());

        // Act & Assert
        assertThatExceptionOfType(CodeDejaUtilise.class).isThrownBy(() -> creer("sarm-1000", montage.formule()));
    }

    @Test
    void doitRefuserUnIndicateurAuDelaDuMaximumDuTenant() {
        // Arrange
        Indicateur existant = AnalytiqueFabrique.indicateur(locataire, "existant");
        IndicateurRepository sature = new IndicateurRepository() {
            @Override
            public void ajouter(Indicateur indicateur) {
                throw new AssertionError("aucun ajout au-delà du maximum");
            }

            @Override
            public Optional<Indicateur> charger(LocataireId tenant, IndicateurId indicateur) {
                return Optional.empty();
            }

            @Override
            public void mettreAJour(Indicateur indicateur) {
                throw new AssertionError("aucune mise à jour");
            }

            @Override
            public boolean codeUtilise(LocataireId tenant, CodeIndicateur code) {
                return false;
            }

            @Override
            public List<Indicateur> lister(LocataireId tenant) {
                return Collections.nCopies(MAXIMUM, existant);
            }
        };

        // Act & Assert
        assertThatExceptionOfType(IndicateursTropNombreux.class).isThrownBy(() -> montage.creation(sature).traiter(
                new CreerIndicateurCommande(locataire, saisie("de-trop", montage.formule()), CONSEILLERE)));
    }

    @Test
    void doitReviserLaFormuleEnNouvelleVersion() {
        // Arrange
        IndicateurId id = creer("sarm-1000", montage.formule());
        SaisieFormuleVue revisee = new SaisieFormuleVue(Optional.of(montage.programme), Set.of(montage.confirme, montage.aValider),
                Optional.of("PATIENTS_JOURS"), Optional.empty(), Optional.of(10_000));

        // Act
        montage.revision().traiter(new ReviserIndicateurCommande(locataire, id.valeur(), revisee, new Acteur("conseillere-2")));

        // Assert
        assertThat(montage.liste().traiter(new ListerIndicateursRequete(locataire))).singleElement().satisfies(vue -> {
            assertThat(vue.version()).isEqualTo(2);
            assertThat(vue.formule().multiplicateur()).isEqualTo(10_000);
            assertThat(vue.formule().etats()).containsExactlyInAnyOrder(montage.confirme, montage.aValider);
        });
    }

    @Test
    void doitRefuserDeReviserUnIndicateurInconnu() {
        // Act & Assert
        assertThatExceptionOfType(IndicateurIntrouvable.class).isThrownBy(() -> montage.revision().traiter(new ReviserIndicateurCommande(
                locataire, UUID.randomUUID(), montage.formule(), CONSEILLERE)));
    }

    @Test
    void doitRefuserUneRevisionInvalide() {
        // Arrange
        IndicateurId id = creer("sarm-1000", montage.formule());
        SaisieFormuleVue invalide = new SaisieFormuleVue(Optional.of(montage.programme), Set.of(), Optional.empty(), Optional.empty(),
                Optional.of(1));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> montage.revision().traiter(new ReviserIndicateurCommande(
                        locataire, id.valeur(), invalide, CONSEILLERE)))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("denominateur", "analytique.formule.denominateur-inconnu"));
    }

    @Test
    void doitCalculerLeTauxDesCasConfirmesPourMillePatientsJours() {
        // Arrange
        IndicateurId id = creer("sarm-1000", montage.formule());
        montage.voisins.denominateurs(220, montage.ventilateur.toString(), 40);
        cas(LocalDate.parse("2026-03-02"), Optional.of(montage.hull), Optional.of(montage.confirme));
        cas(LocalDate.parse("2026-03-10"), Optional.of(montage.hull), Optional.of(montage.confirme));
        cas(LocalDate.parse("2026-03-31"), Optional.of(montage.hull), Optional.of(montage.confirme));
        cas(LocalDate.parse("2026-03-15"), Optional.of(montage.hull), Optional.of(montage.aValider));
        cas(LocalDate.parse("2026-04-01"), Optional.of(montage.hull), Optional.of(montage.confirme));

        // Act
        Optional<ResultatIndicateurVue> resultat = montage.calcul().traiter(requete(id.valeur(), Optional.of(montage.hull)));

        // Assert
        assertThat(resultat).get().satisfies(vue -> {
            assertThat(vue.calcul()).isEqualTo(new ResultatIndicateurVue.Calcul(3, 220, Optional.of(new BigDecimal("13.64"))));
            assertThat(vue.indicateur().version()).isEqualTo(1);
            assertThat(vue.installationId()).isEqualTo(montage.hull);
            assertThat(vue.debut()).isEqualTo(DEBUT.orElseThrow());
        });
        assertThat(montage.voisins.filtres()).singleElement().satisfies(filtre -> {
            assertThat(filtre.programme()).isEqualTo(montage.programme);
            assertThat(filtre.installations()).contains(Set.of(montage.hull));
        });
    }

    @Test
    void doitCalculerSurLeDenominateurDExpositionEtRendreNonCalculableUnDenominateurNul() {
        // Arrange
        IndicateurId id = creer("pav-1000", new SaisieFormuleVue(Optional.of(montage.programme), Set.of(), Optional.of("EXPOSITION"),
                Optional.of(montage.ventilateur), Optional.of(1000)));
        cas(LocalDate.parse("2026-03-02"), Optional.of(montage.hull), Optional.empty());

        // Act
        Optional<ResultatIndicateurVue> resultat = montage.calcul().traiter(requete(id.valeur(), Optional.of(montage.hull)));

        // Assert
        assertThat(resultat).get().extracting(ResultatIndicateurVue::calcul)
                .isEqualTo(new ResultatIndicateurVue.Calcul(1, 0, Optional.empty()));
    }

    @Test
    void doitRendreVideUnIndicateurDUnAutreTenant() {
        // Arrange
        IndicateurId id = creer("sarm-1000", montage.formule());

        // Act
        Optional<ResultatIndicateurVue> resultat = montage.calcul().traiter(new CalculerIndicateurRequete(new LocataireId(UUID.randomUUID()),
                id.valeur(), Optional.of(montage.hull), DEBUT, FIN));

        // Assert
        assertThat(resultat).isEmpty();
    }

    @Test
    void doitExigerLInstallation() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> montage.calcul().traiter(requete(UUID.randomUUID(),
                        Optional.empty())))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("installationId", "analytique.installation.requise"));
    }

    @Test
    void doitCacherUneInstallationHorsDeLaPortee() {
        // Arrange
        IndicateurId id = creer("sarm-1000", montage.formule());
        montage.portee.lecture(Set.of(UUID.randomUUID()));

        // Act & Assert
        assertThatExceptionOfType(InstallationIntrouvable.class).isThrownBy(() -> montage.calcul().traiter(requete(id.valeur(),
                Optional.of(montage.hull))));
    }

    @Test
    void doitProposerLesValeursDesCataloguesDesignes() {
        // Act
        ParametresAnalytiqueVue parametres = montage.parametres().traiter(new LireParametresAnalytiqueRequete(locataire));

        // Assert
        assertThat(parametres.programmes()).hasSize(2);
        assertThat(parametres.etats()).hasSize(2);
        assertThat(parametres.typesExposition()).singleElement().extracting(ValeurCatalogueVue::id).isEqualTo(montage.ventilateur);
    }

    @Test
    void doitNeRienProposerSansCatalogueDesigne() {
        // Arrange
        LireParametresAnalytiqueGestionnaire lecture = new LireParametresAnalytiqueGestionnaire(new ValeursAnalytiqueGestionnaire(
                montage.catalogues, new VoisinsAnalytiqueFixes(), new ExpositionsFixes()));

        // Act
        ParametresAnalytiqueVue parametres = lecture.traiter(new LireParametresAnalytiqueRequete(locataire));

        // Assert
        assertThat(parametres).isEqualTo(new ParametresAnalytiqueVue(List.of(), List.of(), List.of()));
    }

    private IndicateurId creer(String code, SaisieFormuleVue formule) {
        return montage.creation(montage.memoire).traiter(new CreerIndicateurCommande(locataire, saisie(code, formule), CONSEILLERE));
    }

    private static SaisieIndicateurVue saisie(String code, SaisieFormuleVue formule) {
        return new SaisieIndicateurVue(Optional.of(code), Map.of("fr-CA", "Taux " + code), formule);
    }

    private CalculerIndicateurRequete requete(UUID indicateur, Optional<UUID> installation) {
        return new CalculerIndicateurRequete(locataire, indicateur, installation, DEBUT, FIN);
    }

    private void cas(LocalDate debut, Optional<UUID> installation, Optional<UUID> etat) {
        montage.voisins.cas(new CasListeVue(UUID.randomUUID(), UUID.randomUUID(), installation, debut, etat));
    }
}
