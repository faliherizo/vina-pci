package ca.vinaitsolution.pci.configuration.application;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.configuration.application.commande.DefinirComplementAideCommande;
import ca.vinaitsolution.pci.configuration.application.commande.RetirerComplementAideCommande;
import ca.vinaitsolution.pci.configuration.application.commande.gestionnaire.DefinirComplementAideGestionnaire;
import ca.vinaitsolution.pci.configuration.application.commande.gestionnaire.RetirerComplementAideGestionnaire;
import ca.vinaitsolution.pci.configuration.application.requete.LireComplementAideRequete;
import ca.vinaitsolution.pci.configuration.application.requete.ListerComplementsAideRequete;
import ca.vinaitsolution.pci.configuration.application.requete.gestionnaire.LireComplementAideGestionnaire;
import ca.vinaitsolution.pci.configuration.application.requete.gestionnaire.ListerComplementsAideGestionnaire;
import ca.vinaitsolution.pci.configuration.application.vue.BlocAideVue;
import ca.vinaitsolution.pci.configuration.application.vue.ComplementAideVue;
import ca.vinaitsolution.pci.configuration.domaine.exception.ComplementAideIntrouvable;
import ca.vinaitsolution.pci.configuration.doublure.ComplementAideMemoire;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Compléments d'aide (MT-11 : CA-4, CA-5, CA-T) sur doublure : définition, lecture, liste, retrait. */
class AidesTest {

    private static final Acteur ADMINISTRATRICE = new Acteur("admin-1");
    private static final DefinirComplementAideCommande.SaisieBloc POSTE = new DefinirComplementAideCommande.SaisieBloc(
            Optional.of("PARAGRAPHE"), Optional.of("Joindre l'équipe PCI au poste 1234."), Optional.empty(), Optional.empty());
    private static final DefinirComplementAideCommande.SaisieBloc GUIDE = new DefinirComplementAideCommande.SaisieBloc(
            Optional.of("LIEN"), Optional.empty(), Optional.of("Guide"), Optional.of("/aide"));

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final ComplementAideMemoire memoire = new ComplementAideMemoire();

    private void definir(String cle, Map<String, List<DefinirComplementAideCommande.SaisieBloc>> blocs) {
        new DefinirComplementAideGestionnaire(memoire).traiter(new DefinirComplementAideCommande(locataire, cle, blocs, ADMINISTRATRICE));
    }

    @Test
    void doitDefinirPuisLireLeComplementDUnEcran() {
        // Arrange
        definir("cas", Map.of("fr-CA", List.of(POSTE, GUIDE)));

        // Act
        Optional<ComplementAideVue> lu = new LireComplementAideGestionnaire(memoire).traiter(new LireComplementAideRequete(locataire, "cas"));

        // Assert
        assertThat(lu).get().satisfies(vue -> assertThat(vue.blocs().get("fr-CA")).containsExactly(
                new BlocAideVue("PARAGRAPHE", Optional.of("Joindre l'équipe PCI au poste 1234."), Optional.empty(), Optional.empty()),
                new BlocAideVue("LIEN", Optional.empty(), Optional.of("Guide"), Optional.of("/aide"))));
        assertThat(new LireComplementAideGestionnaire(memoire).traiter(new LireComplementAideRequete(new LocataireId(UUID.randomUUID()),
                "cas"))).isEmpty();
    }

    @Test
    void doitRefuserUnLienJavascriptSurSonBloc() {
        // Arrange
        Map<String, List<DefinirComplementAideCommande.SaisieBloc>> blocs = Map.of("fr-CA", List.of(POSTE,
                new DefinirComplementAideCommande.SaisieBloc(Optional.of("LIEN"), Optional.empty(), Optional.of("Voir"),
                        Optional.of("javascript:alert(1)"))));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> definir("cas", blocs))
                .satisfies(erreur -> assertThat(erreur.erreurs()).containsExactly(
                        new ErreurChamp("blocs.fr-CA[1].adresse", "configuration.aide.lien-invalide")));
    }

    @Test
    void doitRefuserUnTypeDeBlocInconnuOuAbsent() {
        // Arrange
        Map<String, List<DefinirComplementAideCommande.SaisieBloc>> blocs = Map.of("fr-CA", List.of(
                new DefinirComplementAideCommande.SaisieBloc(Optional.of("IMAGE"), Optional.empty(), Optional.empty(), Optional.empty()),
                new DefinirComplementAideCommande.SaisieBloc(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty())));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> definir("cas", blocs))
                .satisfies(erreur -> assertThat(erreur.erreurs()).extracting(ErreurChamp::champ)
                        .containsExactly("blocs.fr-CA[0].type", "blocs.fr-CA[1].type"));
    }

    @Test
    void doitRefuserUneCleDEcranMalFormee() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> definir("../cas", Map.of("fr-CA", List.of(POSTE))))
                .satisfies(erreur -> assertThat(erreur.erreurs()).extracting(ErreurChamp::champ).containsExactly("cle"));
    }

    @Test
    void doitListerEtRetirerLesComplements() {
        // Arrange
        definir("sejours", Map.of("fr-CA", List.of(POSTE)));
        definir("cas", Map.of("fr-CA", List.of(POSTE)));

        // Act
        new RetirerComplementAideGestionnaire(memoire).traiter(new RetirerComplementAideCommande(locataire, "sejours", ADMINISTRATRICE));

        // Assert
        assertThat(new ListerComplementsAideGestionnaire(memoire).traiter(new ListerComplementsAideRequete(locataire)))
                .extracting(ComplementAideVue::cle).containsExactly("cas");
    }

    @Test
    void doitRefuserDeRetirerUnComplementAbsent() {
        // Act & Assert
        assertThatExceptionOfType(ComplementAideIntrouvable.class).isThrownBy(() -> new RetirerComplementAideGestionnaire(memoire)
                .traiter(new RetirerComplementAideCommande(locataire, "cas", ADMINISTRATRICE)));
    }
}
