package ca.vinaitsolution.pci.evenement.application;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.evenement.EvenementDomaine;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.configuration.domaine.entite.Formulaire;
import ca.vinaitsolution.pci.configuration.domaine.valeur.ChampFormulaire;
import ca.vinaitsolution.pci.configuration.domaine.valeur.ContraintesChamp;
import ca.vinaitsolution.pci.configuration.domaine.valeur.FormulaireId;
import ca.vinaitsolution.pci.configuration.domaine.valeur.Signature;
import ca.vinaitsolution.pci.configuration.domaine.valeur.TypeChamp;
import ca.vinaitsolution.pci.configuration.doublure.FormulaireMemoire;
import ca.vinaitsolution.pci.configuration.infrastructure.publication.adaptateur.RepertoireFormulairesAdaptateur;
import ca.vinaitsolution.pci.evenement.application.commande.SaisirEvenementCommande;
import ca.vinaitsolution.pci.evenement.application.commande.gestionnaire.ControleValeursGestionnaire;
import ca.vinaitsolution.pci.evenement.application.commande.gestionnaire.SaisirEvenementGestionnaire;
import ca.vinaitsolution.pci.evenement.application.commande.gestionnaire.SignalementComplicationGestionnaire;
import ca.vinaitsolution.pci.evenement.application.port.UniteDeTravailEvenement;
import ca.vinaitsolution.pci.evenement.application.requete.ListerEvenementsRequete;
import ca.vinaitsolution.pci.evenement.application.requete.ListerFormulairesSaisieRequete;
import ca.vinaitsolution.pci.evenement.application.requete.gestionnaire.ListerEvenementsGestionnaire;
import ca.vinaitsolution.pci.evenement.application.requete.gestionnaire.ListerFormulairesSaisieGestionnaire;
import ca.vinaitsolution.pci.evenement.application.vue.EvenementAfficheVue;
import ca.vinaitsolution.pci.evenement.application.vue.FormulaireSaisieVue;
import ca.vinaitsolution.pci.evenement.application.vue.SaisieEvenementVue;
import ca.vinaitsolution.pci.evenement.domaine.entite.AlertesComplication;
import ca.vinaitsolution.pci.evenement.domaine.evenement.ComplicationSignalee;
import ca.vinaitsolution.pci.evenement.domaine.exception.PatientInconnu;
import ca.vinaitsolution.pci.evenement.doublure.AlertesComplicationMemoire;
import ca.vinaitsolution.pci.evenement.doublure.EvenementMemoire;
import ca.vinaitsolution.pci.surveillance.doublure.VoisinsCasFixes;
import ca.vinaitsolution.pci.surveillance.doublure.VoisinsSurveillanceFixes;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Saisie et lecture des événements de la fiche (MT-06 b, règles 4 et 5 ; CA-1, CA-2, CA-4). */
class CommandesEvenementTest {

    private static final Acteur AUTEURE = new Acteur("conseillere-1");
    private static final Acteur APPROBATRICE = new Acteur("conseillere-2");
    private static final Instant LE = Instant.parse("2026-11-12T13:00:00Z");

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final EvenementMemoire memoire = new EvenementMemoire();
    private final AlertesComplicationMemoire alertes = new AlertesComplicationMemoire();
    private final List<EvenementDomaine> publies = new ArrayList<>();
    private final FormulaireMemoire formulaires = new FormulaireMemoire();
    private final RepertoireFormulairesAdaptateur repertoire = new RepertoireFormulairesAdaptateur(formulaires);
    private final VoisinsSurveillanceFixes catalogues = new VoisinsSurveillanceFixes();
    private final VoisinsCasFixes voisins = new VoisinsCasFixes();
    private final UUID sites = catalogues.catalogue("sites");
    private final UUID profond = UUID.randomUUID();
    private final UUID echu = UUID.randomUUID();
    private final UUID hull = UUID.randomUUID();
    private final UUID patient = voisins.patient();
    private final Formulaire formulaire;

    CommandesEvenementTest() {
        catalogues.valeur(sites, profond, true);
        catalogues.valeur(sites, echu, false);
        voisins.installation(hull, true);
        formulaire = Formulaire.creer(new Formulaire.Identite(new FormulaireId(UUID.randomUUID()), locataire, "iso"), Map.of("fr-CA", "ISO"),
                champs(), new Signature(AUTEURE, LE));
        formulaire.publier(new Signature(APPROBATRICE, LE));
        formulaires.ajouter(formulaire);
    }

    private List<ChampFormulaire> champs() {
        return List.of(
                new ChampFormulaire("site", Map.of("fr-CA", "Site"), TypeChamp.LISTE, true,
                        new ContraintesChamp(Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(sites))),
                new ChampFormulaire("delai", Map.of("fr-CA", "Délai"), TypeChamp.NOMBRE, false,
                        new ContraintesChamp(Optional.empty(), Optional.of(BigDecimal.ZERO), Optional.of(BigDecimal.valueOf(90)), Optional.empty())),
                new ChampFormulaire("note", Map.of("fr-CA", "Note"), TypeChamp.TEXTE, false,
                        new ContraintesChamp(Optional.of(5), Optional.empty(), Optional.empty(), Optional.empty())),
                new ChampFormulaire("resume", Map.of("fr-CA", "Résumé"), TypeChamp.TEXTE, false, ContraintesChamp.AUCUNE),
                new ChampFormulaire("date", Map.of("fr-CA", "Date"), TypeChamp.DATE, false, ContraintesChamp.AUCUNE),
                new ChampFormulaire("reprise", Map.of("fr-CA", "Reprise"), TypeChamp.BOOLEEN, false, ContraintesChamp.AUCUNE));
    }

    @Test
    void doitSaisirUnEvenementCompletAvecLaVersionPubliee() {
        // Act
        saisir(Map.of("site", profond.toString(), "delai", " 12.5 ", "note", "court", "resume", "x", "date", "2026-11-01", "reprise", "true"));

        // Assert
        assertThat(memoire.evenements()).singleElement().satisfies(evenement -> {
            assertThat(evenement.contexte().formulaire().version()).isEqualTo(1);
            assertThat(evenement.valeurs()).containsEntry("delai", "12.5").hasSize(6);
            assertThat(evenement.declaration().acteur()).isEqualTo(AUTEURE);
        });
    }

    @Test
    void doitPublierUnSignalementPourUnFormulaireDesigne() {
        // Arrange
        alertes.enregistrer(new AlertesComplication(locataire,
                Set.of(new ca.vinaitsolution.pci.evenement.domaine.valeur.FormulaireId(formulaire.id().valeur()))));

        // Act
        saisir(Map.of("site", profond.toString()));

        // Assert
        assertThat(publies).containsExactly(new ComplicationSignalee(locataire, memoire.evenements().getFirst().id().valeur(),
                formulaire.id().valeur(), hull));
    }

    @Test
    void doitNeRienPublierPourUnFormulaireNonDesigne() {
        // Act
        saisir(Map.of("site", profond.toString()));

        // Assert
        assertThat(memoire.evenements()).hasSize(1);
        assertThat(publies).isEmpty();
    }

    @Test
    void doitRendreLIdentifiantDeLEvenementSaisi() {
        // Act
        var id = gestionnaire().traiter(new SaisirEvenementCommande(locataire, patient, new SaisieEvenementVue(
                Optional.of(formulaire.id().valeur()), Optional.of(hull), Optional.of(LocalDateTime.parse("2026-11-12T08:00")),
                Map.of("site", profond.toString())), AUTEURE));

        // Assert
        assertThat(id).isEqualTo(memoire.evenements().getFirst().id());
    }

    @Test
    void doitReconnaitreUneComplicationDUnFormulaireDesigne() {
        // Arrange
        saisir(Map.of("site", profond.toString()));
        alertes.enregistrer(new AlertesComplication(locataire,
                Set.of(new ca.vinaitsolution.pci.evenement.domaine.valeur.FormulaireId(formulaire.id().valeur()))));

        // Act
        boolean estComplication = new SignalementComplicationGestionnaire(alertes, publies::add).signaler(memoire.evenements().getFirst());

        // Assert
        assertThat(estComplication).isTrue();
    }

    @Test
    void doitNePasReconnaitreDeComplicationHorsDesignation() {
        // Arrange
        saisir(Map.of("site", profond.toString()));

        // Act
        boolean estComplication = new SignalementComplicationGestionnaire(alertes, publies::add).signaler(memoire.evenements().getFirst());

        // Assert
        assertThat(estComplication).isFalse();
    }

    @Test
    void doitSignalerUneErreurParChamp() {
        // Arrange
        Map<String, String> valeurs = new HashMap<>(Map.of("site", echu.toString(), "delai", "91", "note", "trop long", "date", "hier",
                "reprise", "peut-être", "inconnu", "x"));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> saisir(valeurs))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("valeurs.inconnu", "evenement.valeur.champ-inconnu"),
                        new ErreurChamp("valeurs.site", "evenement.valeur.hors-liste"),
                        new ErreurChamp("valeurs.delai", "evenement.valeur.hors-bornes"),
                        new ErreurChamp("valeurs.note", "evenement.valeur.trop-longue"),
                        new ErreurChamp("valeurs.date", "evenement.valeur.date-invalide"),
                        new ErreurChamp("valeurs.reprise", "evenement.valeur.booleen-invalide"));
    }

    @Test
    void doitExigerLesChampsObligatoiresEtUnNombre() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> saisir(Map.of("site", " ", "delai", "douze", "reprise", "false")))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("valeurs.site", "evenement.valeur.requise"),
                        new ErreurChamp("valeurs.delai", "evenement.valeur.nombre-invalide"));
    }

    @Test
    void doitAccepterLeMinimumExact() {
        // Act
        saisir(Map.of("site", profond.toString(), "delai", "0"));

        // Assert
        assertThat(memoire.evenements()).singleElement().satisfies(evenement -> assertThat(evenement.valeurs()).containsEntry("delai", "0"));
    }

    @Test
    void doitAccepterLeMaximumExact() {
        // Act
        saisir(Map.of("site", profond.toString(), "delai", "90"));

        // Assert
        assertThat(memoire.evenements()).singleElement().satisfies(evenement -> assertThat(evenement.valeurs()).containsEntry("delai", "90"));
    }

    @Test
    void doitOmettreLesValeursBlanches() {
        // Act
        saisir(Map.of("site", profond.toString(), "resume", "  "));

        // Assert
        assertThat(memoire.evenements()).singleElement().satisfies(evenement -> assertThat(evenement.valeurs()).containsOnlyKeys("site"));
    }

    @Test
    void doitRefuserUnNombreSousLeMinimum() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> saisir(Map.of("site", profond.toString(), "delai", "-1")))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("valeurs.delai", "evenement.valeur.hors-bornes"));
    }

    @Test
    void doitExigerUnFormulairePublieUneInstallationDeLaPorteeEtUnMomentPasse() {
        // Arrange
        voisins.limiterA(Set.of(UUID.randomUUID()));
        SaisieEvenementVue saisie = new SaisieEvenementVue(Optional.of(UUID.randomUUID()), Optional.of(hull),
                Optional.of(LocalDateTime.parse("2026-11-13T08:00")), Map.of());

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> gestionnaire().traiter(new SaisirEvenementCommande(locataire,
                        patient, saisie, AUTEURE)))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("formulaireId", "evenement.formulaire-inconnu"),
                        new ErreurChamp("installationId", "evenement.installation-hors-portee"),
                        new ErreurChamp("moment", "evenement.moment-futur"));
    }

    @Test
    void doitExigerLeMomentEtLInstallation() {
        // Arrange
        SaisieEvenementVue saisie = new SaisieEvenementVue(Optional.empty(), Optional.empty(), Optional.empty(), Map.of());

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> gestionnaire().traiter(new SaisirEvenementCommande(locataire,
                        patient, saisie, AUTEURE)))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("formulaireId", "evenement.formulaire-inconnu"),
                        new ErreurChamp("installationId", "evenement.installation-hors-portee"),
                        new ErreurChamp("moment", "evenement.moment-requis"));
    }

    @Test
    void doitRefuserUneInstallationInconnueDuTenant() {
        // Arrange
        SaisieEvenementVue saisie = new SaisieEvenementVue(Optional.of(formulaire.id().valeur()), Optional.of(UUID.randomUUID()),
                Optional.of(LocalDateTime.parse("2026-11-10T08:00")), Map.of("site", profond.toString()));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> gestionnaire().traiter(new SaisirEvenementCommande(locataire,
                patient, saisie, AUTEURE)));
    }

    @Test
    void doitRefuserUnPatientInconnu() {
        // Act & Assert
        assertThatExceptionOfType(PatientInconnu.class).isThrownBy(() -> gestionnaire().traiter(new SaisirEvenementCommande(locataire,
                UUID.randomUUID(), new SaisieEvenementVue(Optional.empty(), Optional.empty(), Optional.empty(), Map.of()), AUTEURE)));
    }

    @Test
    void doitAfficherChaqueEvenementSelonSaVersionEtLibellerSesValeursDeListe() {
        // Arrange
        saisir(Map.of("site", profond.toString()));
        formulaire.rediger(champs().subList(0, 1), new Signature(AUTEURE, LE));
        formulaire.publier(new Signature(APPROBATRICE, LE));
        formulaires.mettreAJour(formulaire);

        // Act
        Page<EvenementAfficheVue> page = new ListerEvenementsGestionnaire(memoire, voisins, repertoire, catalogues)
                .traiter(new ListerEvenementsRequete(locataire, patient, new Pagination(1, 10)));

        // Assert
        assertThat(page.elements()).singleElement().satisfies(vue -> {
            assertThat(vue.formulaire()).get().satisfies(publie -> {
                assertThat(publie.version()).isEqualTo(1);
                assertThat(publie.champs()).hasSize(6);
            });
            assertThat(vue.valeursDeListe()).containsOnlyKeys(profond.toString());
        });
    }

    @Test
    void doitLibellerUneValeurDeListeCommuneADeuxChamps() {
        // Arrange
        formulaire.rediger(List.of(champs().get(0), new ChampFormulaire("autre-site", Map.of("fr-CA", "Autre site"), TypeChamp.LISTE, false,
                new ContraintesChamp(Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(sites)))), new Signature(AUTEURE, LE));
        formulaire.publier(new Signature(APPROBATRICE, LE));
        formulaires.mettreAJour(formulaire);
        saisir(Map.of("site", profond.toString(), "autre-site", profond.toString()));

        // Act
        Page<EvenementAfficheVue> page = new ListerEvenementsGestionnaire(memoire, voisins, repertoire, catalogues)
                .traiter(new ListerEvenementsRequete(locataire, patient, new Pagination(1, 10)));

        // Assert
        assertThat(page.elements()).singleElement().satisfies(vue -> assertThat(vue.valeursDeListe()).containsOnlyKeys(profond.toString()));
    }

    @Test
    void doitRefuserLaLectureDUnPatientInconnu() {
        // Act & Assert
        assertThatExceptionOfType(PatientInconnu.class).isThrownBy(() -> new ListerEvenementsGestionnaire(memoire, voisins, repertoire, catalogues)
                .traiter(new ListerEvenementsRequete(locataire, UUID.randomUUID(), new Pagination(1, 10))));
    }

    @Test
    void doitProposerLesFormulairesPubliesAvecLesSeulesValeursEnVigueur() {
        // Act
        List<FormulaireSaisieVue> proposes = new ListerFormulairesSaisieGestionnaire(repertoire, catalogues)
                .traiter(new ListerFormulairesSaisieRequete(locataire));

        // Assert
        assertThat(proposes).singleElement().satisfies(vue -> {
            assertThat(vue.options()).containsOnlyKeys("site");
            assertThat(vue.options().get("site")).extracting(option -> option.id()).containsExactly(profond);
        });
    }

    private void saisir(Map<String, String> valeurs) {
        gestionnaire().traiter(new SaisirEvenementCommande(locataire, patient, new SaisieEvenementVue(Optional.of(formulaire.id().valeur()),
                Optional.of(hull), Optional.of(LocalDateTime.parse("2026-11-12T08:00")), valeurs), AUTEURE));
    }

    private SaisirEvenementGestionnaire gestionnaire() {
        return new SaisirEvenementGestionnaire(memoire, new SaisirEvenementGestionnaire.Voisins(voisins, voisins, repertoire, voisins),
                new ControleValeursGestionnaire(catalogues), new SaisirEvenementGestionnaire.Services(UUID::randomUUID, new Horloge() {
                    @Override
                    public Instant maintenant() {
                        return LE;
                    }

                    @Override
                    public LocalDate aujourdhui() {
                        return LocalDate.parse("2026-11-12");
                    }
                }, new SignalementComplicationGestionnaire(alertes, publies::add), new UniteDeTravailEvenement() {
                    @Override
                    public <T> T executer(Supplier<T> traitement) {
                        return traitement.get();
                    }
                }));
    }
}
