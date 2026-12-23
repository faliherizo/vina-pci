package ca.vinaitsolution.pci.evenement.application;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.configuration.application.port.RepertoireFormulaires;
import ca.vinaitsolution.pci.configuration.application.vue.FormulairePublieVue;
import ca.vinaitsolution.pci.configuration.domaine.entite.Formulaire;
import ca.vinaitsolution.pci.configuration.domaine.valeur.ChampFormulaire;
import ca.vinaitsolution.pci.configuration.domaine.valeur.ContraintesChamp;
import ca.vinaitsolution.pci.configuration.domaine.valeur.FormulaireId;
import ca.vinaitsolution.pci.configuration.domaine.valeur.Signature;
import ca.vinaitsolution.pci.configuration.domaine.valeur.TypeChamp;
import ca.vinaitsolution.pci.configuration.doublure.FormulaireMemoire;
import ca.vinaitsolution.pci.configuration.infrastructure.publication.adaptateur.RepertoireFormulairesAdaptateur;
import ca.vinaitsolution.pci.evenement.application.commande.DesignerAlertesComplicationCommande;
import ca.vinaitsolution.pci.evenement.application.commande.gestionnaire.DesignerAlertesComplicationGestionnaire;
import ca.vinaitsolution.pci.evenement.application.requete.LireAlertesComplicationRequete;
import ca.vinaitsolution.pci.evenement.application.requete.gestionnaire.LireAlertesComplicationGestionnaire;
import ca.vinaitsolution.pci.evenement.application.vue.AlertesComplicationVue;
import ca.vinaitsolution.pci.evenement.doublure.AlertesComplicationMemoire;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.tuple;

/** Désignation et lecture des formulaires d'alerte (ST-23, règles 1 et 2 ; CA-3, CA-4). */
class AlertesComplicationApplicationTest {

    private static final Acteur PILOTE = new Acteur("pilote-1");
    private static final Instant LE = Instant.parse("2026-11-12T13:00:00Z");

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final AlertesComplicationMemoire memoire = new AlertesComplicationMemoire();
    private final FormulaireMemoire formulaires = new FormulaireMemoire();
    private final RepertoireFormulairesAdaptateur repertoire = new RepertoireFormulairesAdaptateur(formulaires);
    private final DesignerAlertesComplicationGestionnaire designation = new DesignerAlertesComplicationGestionnaire(memoire, repertoire);
    private final LireAlertesComplicationGestionnaire lecture = new LireAlertesComplicationGestionnaire(memoire, repertoire);

    @Test
    void doitDesignerPuisLireLesFormulairesTriesParCode() {
        // Arrange
        publie("iso");
        UUID dacd = publie("dacd");
        designation.traiter(new DesignerAlertesComplicationCommande(locataire, List.of(dacd), PILOTE));

        // Act
        Optional<AlertesComplicationVue> vue = lecture.traiter(new LireAlertesComplicationRequete(locataire));

        // Assert
        assertThat(vue.orElseThrow().formulaires()).extracting(AlertesComplicationVue.Formulaire::code,
                AlertesComplicationVue.Formulaire::estDesigne).containsExactly(tuple("dacd", true), tuple("iso", false));
    }

    @Test
    void doitTrierParCodeMemeUnRepertoireNonTrie() {
        // Arrange
        publie("dacd");
        publie("iso");
        LireAlertesComplicationGestionnaire inversee = new LireAlertesComplicationGestionnaire(memoire, new RepertoireInverse(repertoire));

        // Act
        Optional<AlertesComplicationVue> vue = inversee.traiter(new LireAlertesComplicationRequete(locataire));

        // Assert
        assertThat(vue.orElseThrow().formulaires()).extracting(AlertesComplicationVue.Formulaire::code).containsExactly("dacd", "iso");
    }

    @Test
    void doitRemplacerLaDesignationPrecedente() {
        // Arrange
        designation.traiter(new DesignerAlertesComplicationCommande(locataire, List.of(publie("dacd")), PILOTE));

        // Act
        designation.traiter(new DesignerAlertesComplicationCommande(locataire, List.of(), PILOTE));

        // Assert
        assertThat(memoire.charger(locataire).formulaires()).isEmpty();
    }

    @Test
    void doitRefuserUnFormulaireInconnuDuTenant() {
        // Arrange
        DesignerAlertesComplicationCommande commande = new DesignerAlertesComplicationCommande(locataire,
                List.of(publie("dacd"), UUID.randomUUID()), PILOTE);

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> designation.traiter(commande))
                .extracting(ValidationEchouee::erreurs)
                .isEqualTo(List.of(new ErreurChamp("formulaires", "evenement.alertes.formulaire-inconnu")));
    }

    private UUID publie(String code) {
        Formulaire formulaire = Formulaire.creer(new Formulaire.Identite(new FormulaireId(UUID.randomUUID()), locataire, code),
                Map.of("fr-CA", code), List.of(new ChampFormulaire("note", Map.of("fr-CA", "Note"), TypeChamp.TEXTE, false,
                        ContraintesChamp.AUCUNE)), new Signature(PILOTE, LE));
        formulaire.publier(new Signature(new Acteur("approbatrice-1"), LE));
        formulaires.ajouter(formulaire);
        return formulaire.id().valeur();
    }

    /** Répertoire rendant les formulaires publiés dans l'ordre inverse de celui de l'adaptateur. */
    private record RepertoireInverse(RepertoireFormulaires source) implements RepertoireFormulaires {

        @Override
        public Optional<FormulairePublieVue> publie(LocataireId locataire, String formulaireId) {
            return source.publie(locataire, formulaireId);
        }

        @Override
        public Optional<FormulairePublieVue> version(LocataireId locataire, String formulaireId, int version) {
            return source.version(locataire, formulaireId, version);
        }

        @Override
        public List<FormulairePublieVue> publies(LocataireId locataire) {
            return source.publies(locataire).reversed();
        }
    }
}
