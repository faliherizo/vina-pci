package ca.vinaitsolution.pci.audit.application;

import ca.vinaitsolution.pci.audit.application.commande.ProduireDossierPreuvesCommande;
import ca.vinaitsolution.pci.audit.application.commande.gestionnaire.ExporterJournalGestionnaire;
import ca.vinaitsolution.pci.audit.application.commande.gestionnaire.ProduireDossierPreuvesGestionnaire;
import ca.vinaitsolution.pci.audit.application.port.ConsultationLecture;
import ca.vinaitsolution.pci.audit.application.port.FormatJournal;
import ca.vinaitsolution.pci.audit.application.port.InspectionIsolement;
import ca.vinaitsolution.pci.audit.application.requete.gestionnaire.AttesterIsolementGestionnaire;
import ca.vinaitsolution.pci.audit.application.requete.gestionnaire.VerifierChaineGestionnaire;
import ca.vinaitsolution.pci.audit.application.vue.ConsultationVue;
import ca.vinaitsolution.pci.audit.application.vue.DossierPreuvesVue;
import ca.vinaitsolution.pci.audit.application.vue.EntreeJournalVue;
import ca.vinaitsolution.pci.audit.application.vue.FichierJournalVue;
import ca.vinaitsolution.pci.audit.application.vue.TableIsolementVue;
import ca.vinaitsolution.pci.audit.application.vue.VerificationChaineVue;
import ca.vinaitsolution.pci.audit.doublure.JournalFabrique;
import ca.vinaitsolution.pci.audit.doublure.JournalMemoire;
import ca.vinaitsolution.pci.audit.domaine.exception.DossierPreuvesTropVolumineux;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Dossier de preuves (MT-09 c) : consultations lues sur toutes les pages, au plus {@value ProduireDossierPreuvesGestionnaire#MAXIMUM}. */
class DossierPreuvesApplicationTest {

    private static final Instant MAINTENANT = Instant.parse("2026-11-12T21:00:00Z");
    private static final Optional<LocalDate> JOUR = Optional.of(LocalDate.parse("2026-11-12"));
    private static final LocataireId LOCATAIRE = new LocataireId(UUID.randomUUID());

    private final AtomicReference<DossierPreuvesVue> assemble = new AtomicReference<>();

    @Test
    void doitLireLesConsultationsDeToutesLesPages() {
        // Arrange
        ConsultationLecture lecture = (locataire, criteres, pagination) -> new Page<>(List.of(consultation(pagination.page())),
                pagination.page(), Pagination.TAILLE_MAXIMALE, Pagination.TAILLE_MAXIMALE + 1L);

        // Act
        FichierJournalVue fichier = produire(lecture);

        // Assert
        assertThat(fichier.nom()).isEqualTo("dossier-preuves-2026-11-12_2026-11-12");
        assertThat(fichier.format()).isEqualTo("ZIP");
        assertThat(assemble.get().consultations()).extracting(ConsultationVue::acteur).containsExactly("page-1", "page-2");
        assertThat(new String(assemble.get().journal().contenu(), StandardCharsets.UTF_8)).isEqualTo("0;true");
    }

    @Test
    void doitAccepterDixMilleConsultationsExactement() {
        // Arrange
        ConsultationLecture lecture = (locataire, criteres, pagination) -> new Page<>(List.of(), pagination.page(),
                Pagination.TAILLE_MAXIMALE, ProduireDossierPreuvesGestionnaire.MAXIMUM);

        // Act
        FichierJournalVue fichier = produire(lecture);

        // Assert
        assertThat(fichier.contenu()).containsExactly(7);
    }

    @Test
    void doitRefuserPlusDeDixMilleConsultations() {
        // Arrange
        ConsultationLecture lecture = (locataire, criteres, pagination) -> new Page<>(List.of(), pagination.page(),
                Pagination.TAILLE_MAXIMALE, ProduireDossierPreuvesGestionnaire.MAXIMUM + 1L);

        // Act & Assert
        assertThatExceptionOfType(DossierPreuvesTropVolumineux.class).isThrownBy(() -> produire(lecture));
    }

    private FichierJournalVue produire(ConsultationLecture lecture) {
        JournalMemoire memoire = new JournalMemoire();
        ExporterJournalGestionnaire journal = new ExporterJournalGestionnaire(memoire,
                new VerifierChaineGestionnaire(memoire, JournalFabrique.EMPREINTE::apply), List.of(new FormatCompte()));
        InspectionIsolement inspection = new InspectionFixe(List.of(new TableIsolementVue("patient.patient", true, true, true, false)));
        ProduireDossierPreuvesGestionnaire gestionnaire = new ProduireDossierPreuvesGestionnaire(journal, lecture,
                new AttesterIsolementGestionnaire(inspection, new HorlogeFixe()), dossier -> {
                    assemble.set(dossier);
                    return new byte[] {7};
                });
        return gestionnaire.traiter(new ProduireDossierPreuvesCommande(LOCATAIRE, JOUR, JOUR));
    }

    private static ConsultationVue consultation(int page) {
        return new ConsultationVue(UUID.randomUUID(), "page-" + page, "DEMASQUAGE_IDENTIFIANT", UUID.randomUUID(), UUID.randomUUID(),
                Optional.empty(), MAINTENANT);
    }

    /** Inspection simulée : une table isolée, rôle sans contournement. */
    private record InspectionFixe(List<TableIsolementVue> tables) implements InspectionIsolement {

        @Override
        public boolean roleContourneLaRls() {
            return false;
        }
    }

    /** Format du journal réduit au nombre d'entrées et au verdict de la chaîne. */
    private static final class FormatCompte implements FormatJournal {

        @Override
        public String format() {
            return "CSV";
        }

        @Override
        public byte[] produire(List<EntreeJournalVue> entrees, VerificationChaineVue resultat) {
            return (entrees.size() + ";" + resultat.estIntegre()).getBytes(StandardCharsets.UTF_8);
        }
    }

    /** Horloge figée à l'instant de l'attestation. */
    private static final class HorlogeFixe implements Horloge {

        @Override
        public Instant maintenant() {
            return MAINTENANT;
        }

        @Override
        public LocalDate aujourdhui() {
            return JOUR.orElseThrow();
        }
    }
}
