package ca.vinaitsolution.pci.precaution.infrastructure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.persistance.RejeuInterblocage;
import ca.vinaitsolution.pci.precaution.domaine.entite.Precaution;
import ca.vinaitsolution.pci.precaution.domaine.exception.PrecautionDejaLevee;
import ca.vinaitsolution.pci.precaution.domaine.port.PrecautionRepository;
import ca.vinaitsolution.pci.precaution.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.Levee;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.precaution.doublure.PrecautionFabrique;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * Verrouillage optimiste (ADR 0069), exécuté contre chaque moteur : deux personnes lèvent en même temps la même précaution. La
 * seconde a lu la précaution active, mais la première a écrit entre sa lecture et son enregistrement ; sans version de ligne, la
 * seconde écrasait la première sans le savoir. Désormais son écriture échoue, le geste est rejoué sur l'état à jour et le domaine
 * refuse une seconde levée.
 */
public interface LeveesConcurrentesContrat {

    PrecautionRepository precautions();

    RejeuInterblocage rejeu();

    @Test
    default void doitRefuserLaSecondeDeDeuxLeveesSimultaneesDeLaMemePrecaution() {
        // Arrange
        Precaution declaree = PrecautionFabrique.precaution(new LocataireId(UUID.randomUUID()), new PatientRef(UUID.randomUUID()),
                new InstallationRef(UUID.randomUUID()));
        precautions().ajouter(declaree);
        AtomicInteger tentatives = new AtomicInteger();

        // Act
        Throwable erreur = catchThrowable(() -> rejeu().rejouer(() -> leverApresUneLeveeConcurrente(declaree, tentatives)));

        // Assert
        assertThat(erreur).isInstanceOf(PrecautionDejaLevee.class);
        assertThat(tentatives).hasValue(2);
        assertThat(precautions().charger(declaree.locataire(), declaree.id())).get()
                .extracting(relue -> relue.levee().orElseThrow().fin()).isEqualTo(PrecautionFabrique.DEBUT.plusDays(1));
    }

    /** La première tentative lit, puis une autre personne lève la précaution, puis la tentative enregistre sa propre levée. */
    private Void leverApresUneLeveeConcurrente(Precaution declaree, AtomicInteger tentatives) {
        Precaution lue = precautions().charger(declaree.locataire(), declaree.id()).orElseThrow();
        if (tentatives.incrementAndGet() == 1) {
            CompletableFuture.runAsync(() -> lever(declaree, PrecautionFabrique.DEBUT.plusDays(1))).join();
        }
        lue.lever(new Levee(PrecautionFabrique.DEBUT.plusDays(2), PrecautionFabrique.NEGATIVATION));
        precautions().mettreAJour(lue);
        return null;
    }

    private void lever(Precaution declaree, LocalDateTime fin) {
        Precaution concurrente = precautions().charger(declaree.locataire(), declaree.id()).orElseThrow();
        concurrente.lever(new Levee(fin, PrecautionFabrique.NEGATIVATION));
        precautions().mettreAJour(concurrente);
    }
}
