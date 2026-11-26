package ca.vinaitsolution.pci.locataire.application;

import java.util.List;
import ca.vinaitsolution.pci.locataire.domaine.valeur.CodeLocataire;
import ca.vinaitsolution.pci.locataire.application.vue.OrganisationListeeVue;
import ca.vinaitsolution.pci.locataire.application.requete.gestionnaire.ListerOrganisationsGestionnaire;
import ca.vinaitsolution.pci.locataire.application.requete.ListerOrganisationsRequete;
import ca.vinaitsolution.pci.locataire.application.port.OrganisationLecture;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.application.commande.DefinirFournisseurIdentiteCommande;
import ca.vinaitsolution.pci.locataire.application.commande.gestionnaire.DefinirFournisseurIdentiteGestionnaire;
import ca.vinaitsolution.pci.locataire.application.requete.LireOrganisationRequete;
import ca.vinaitsolution.pci.locataire.application.requete.gestionnaire.LireOrganisationGestionnaire;
import ca.vinaitsolution.pci.locataire.application.validator.FournisseurIdentiteValidator;
import ca.vinaitsolution.pci.locataire.application.vue.OrganisationVue;
import ca.vinaitsolution.pci.locataire.domaine.politique.PolitiqueAdresseFournisseur;
import ca.vinaitsolution.pci.locataire.doublure.FournisseurFabrique;
import ca.vinaitsolution.pci.locataire.doublure.FournisseurIdentiteMemoire;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Définition d'un fournisseur et lecture d'une organisation par son code (MT-12 a). */
class FournisseurIdentiteApplicationTest {

    private final FournisseurIdentiteMemoire memoire = new FournisseurIdentiteMemoire();
    private final DefinirFournisseurIdentiteGestionnaire definition = new DefinirFournisseurIdentiteGestionnaire(
            new FournisseurIdentiteValidator(new PolitiqueAdresseFournisseur(false)), memoire);

    @Test
    void doitDefinirLeFournisseurDuTenant() {
        // Arrange
        LocataireId tenant = memoire.inscrire();

        // Act
        definition.traiter(new DefinirFournisseurIdentiteCommande(tenant, new DefinirFournisseurIdentiteCommande.Saisie(
                "https://idp.exemple.ca/a", "https://idp.exemple.ca/a/cles", "client", "api", "api://x/acces", "oid", true, false)));

        // Assert
        assertThat(memoire.charger(tenant)).contains(FournisseurFabrique.actif(tenant, "https://idp.exemple.ca/a"));
    }

    @Test
    void doitRapporterToutesLesErreursEnsemble() {
        // Arrange
        DefinirFournisseurIdentiteCommande commande = new DefinirFournisseurIdentiteCommande(memoire.inscrire(),
                new DefinirFournisseurIdentiteCommande.Saisie("http://a", null, " ", "api", "e", "email", true, false));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> definition.traiter(commande))
                .extracting(ValidationEchouee::erreurs).asList().extracting(erreur -> ((ErreurChamp) erreur).champ())
                .containsExactly("emetteur", "adresseCles", "clientId", "revendicationSujet");
    }

    @Test
    void doitTraiterUnCodeMalFormeCommeIntrouvable() {
        // Arrange
        LireOrganisationGestionnaire lecture = new LireOrganisationGestionnaire(new OrganisationsFixes());

        // Act
        Optional<OrganisationVue> organisation = lecture.traiter(new LireOrganisationRequete("../x"));

        // Assert
        assertThat(organisation).isEmpty();
    }

    @Test
    void doitListerLesSeulesOrganisationsVisibles() {
        // Act
        List<OrganisationListeeVue> visibles = new ListerOrganisationsGestionnaire(new OrganisationsFixes()).traiter(new ListerOrganisationsRequete());

        // Assert
        assertThat(visibles).containsExactly(new OrganisationListeeVue("cisss", "CISSS"));
    }

    /** Lecture fixe : toute organisation existe par son code, une seule est visible. */
    static final class OrganisationsFixes implements OrganisationLecture {

        @Override
        public Optional<OrganisationVue> parCode(CodeLocataire code) {
            return Optional.of(new OrganisationVue(code.valeur(), "Organisation", "https://idp.exemple.ca/a", "client", "etendue"));
        }

        @Override
        public List<OrganisationListeeVue> visibles() {
            return List.of(new OrganisationListeeVue("cisss", "CISSS"));
        }
    }
}
