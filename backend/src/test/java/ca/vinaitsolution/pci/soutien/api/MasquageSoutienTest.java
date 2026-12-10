package ca.vinaitsolution.pci.soutien.api;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.soutien.api.dto.BilletReponse;
import ca.vinaitsolution.pci.soutien.api.dto.MessageDemande;
import ca.vinaitsolution.pci.soutien.api.dto.MessageEditeurDemande;
import ca.vinaitsolution.pci.soutien.api.dto.MessageReponse;
import ca.vinaitsolution.pci.soutien.api.dto.ResumeBilletReponse;
import ca.vinaitsolution.pci.soutien.api.dto.SignalementDemande;
import ca.vinaitsolution.pci.soutien.application.commande.RepondreDemandeurCommande;
import ca.vinaitsolution.pci.soutien.application.commande.RepondreEditeurCommande;
import ca.vinaitsolution.pci.soutien.application.vue.MessageVue;
import ca.vinaitsolution.pci.soutien.domaine.entite.Billet;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Auteur;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;
import ca.vinaitsolution.pci.soutien.domaine.valeur.CaptureChiffree;
import ca.vinaitsolution.pci.soutien.domaine.valeur.TypeCapture;
import ca.vinaitsolution.pci.soutien.doublure.SoutienFabrique;
import ca.vinaitsolution.pci.soutien.infrastructure.persistance.jpa.BilletJpa;
import ca.vinaitsolution.pci.soutien.infrastructure.persistance.jpa.CaptureBilletJpa;
import ca.vinaitsolution.pci.soutien.infrastructure.persistance.jpa.MessageBilletJpa;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Aucun texte saisi (titre, description, message) ni octet de capture n'apparaît dans un {@code toString()} : ce sont eux que
 * l'on journaliserait par mégarde (ADR 0060, normes §3.4). Le texte sensible de test est « Dupont ».
 */
class MasquageSoutienTest {

    private static final String SENSIBLE = "Dupont";
    private static final Instant LE = Instant.parse("2026-12-09T15:00:00Z");

    @ParameterizedTest(name = "{0}")
    @MethodSource("objets")
    void doitMasquerLeTexteSaisi(String classe, Object objet) {
        // Act
        String trace = objet.toString();

        // Assert
        assertThat(trace).doesNotContain(SENSIBLE).startsWith(classe);
    }

    static Stream<Arguments> objets() {
        Billet billet = SoutienFabrique.billet(new LocataireId(UUID.randomUUID()), SoutienFabrique.demandeur());
        UUID id = UUID.randomUUID();
        ResumeBilletReponse resume = new ResumeBilletReponse(id, SENSIBLE, "P1", "NOUVEAU", LE, LE, false, null);
        return Stream.of(
                Arguments.of("SignalementDemande", new SignalementDemande(SENSIBLE, SENSIBLE, "P1", "/", null, null, true, true)),
                Arguments.of("MessageDemande", new MessageDemande(SENSIBLE)),
                Arguments.of("MessageEditeurDemande", new MessageEditeurDemande(SENSIBLE, true)),
                Arguments.of("MessageReponse", new MessageReponse("EDITEUR", SENSIBLE, LE)),
                Arguments.of("ResumeBilletReponse", resume),
                Arguments.of("BilletReponse", new BilletReponse(id, SENSIBLE, "P1", "NOUVEAU", LE, LE, false, null, SENSIBLE, "/",
                        "sujet", LE, LE, null, null, false, List.of(), List.of())),
                Arguments.of("RepondreDemandeurCommande", new RepondreDemandeurCommande(billet.signalement().locataire(),
                        billet.signalement().demandeur(), billet.id(), SENSIBLE)),
                Arguments.of("RepondreEditeurCommande", new RepondreEditeurCommande(billet.id(), SENSIBLE, false)),
                Arguments.of("MessageVue", new MessageVue("DEMANDEUR", SENSIBLE, LE)),
                Arguments.of("BilletJpa", new BilletJpa(billet)),
                Arguments.of("MessageBilletJpa", new MessageBilletJpa(billet.signalement().locataire(), billet.id(),
                        SoutienFabrique.message(Auteur.DEMANDEUR, LE))),
                Arguments.of("CaptureBilletJpa", new CaptureBilletJpa(billet.signalement().locataire(), new BilletId(id),
                        new CaptureChiffree(SENSIBLE.getBytes(), TypeCapture.PNG))));
    }
}
