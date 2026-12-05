package ca.vinaitsolution.pci.notification.doublure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.notification.application.critere.CriteresLecteurAvis;
import ca.vinaitsolution.pci.notification.application.port.AvisLecture;
import ca.vinaitsolution.pci.notification.application.vue.AvisVue;
import ca.vinaitsolution.pci.notification.domaine.entite.Avis;
import ca.vinaitsolution.pci.notification.domaine.port.AvisRepository;
import ca.vinaitsolution.pci.notification.domaine.port.LecturesAvisRepository;
import ca.vinaitsolution.pci.notification.domaine.valeur.AvisId;
import ca.vinaitsolution.pci.notification.domaine.valeur.TypeNotification;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Contrat des avis (ST-32), exécuté contre la doublure et contre Spring Data JPA sur PostgreSQL (LSP, ADR 0009). */
public interface AvisContrat {

    Instant T0 = Instant.parse("2026-12-04T10:00:00Z");
    Acteur CONSEILLERE = new Acteur("conseillere-1");
    Acteur PILOTE = new Acteur("pilote-1");
    CriteresLecteurAvis ALERTES = new CriteresLecteurAvis(CONSEILLERE, Set.of(TypeNotification.ALERTE_PORTEUR));

    AvisRepository avis();

    LecturesAvisRepository lectures();

    AvisLecture lecture();

    private Avis emettre(LocataireId locataire, TypeNotification type, int minutes) {
        Avis nouveau = new Avis(locataire, new AvisId(UUID.randomUUID()), type, T0.plusSeconds(60L * minutes));
        avis().ajouter(nouveau);
        return nouveau;
    }

    @Test
    default void doitRetrouverUnAvisDansSonTenantSeulement() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Avis emis = emettre(locataire, TypeNotification.COMPLICATION, 0);

        // Act
        boolean ailleurs = avis().trouver(new LocataireId(UUID.randomUUID()), emis.id()).isPresent();

        // Assert
        assertThat(avis().trouver(locataire, emis.id())).contains(emis);
        assertThat(ailleurs).isFalse();
    }

    @Test
    default void doitListerLesAvisVisiblesDuPlusRecentAuPlusAncien() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Avis ancien = emettre(locataire, TypeNotification.ALERTE_PORTEUR, 0);
        emettre(locataire, TypeNotification.EVENEMENT_SECURITE, 1);
        Avis recent = emettre(locataire, TypeNotification.ALERTE_PORTEUR, 2);
        emettre(new LocataireId(UUID.randomUUID()), TypeNotification.ALERTE_PORTEUR, 3);

        // Act
        Page<AvisVue> page = lecture().avis(locataire, ALERTES, new Pagination(1, 10));

        // Assert
        assertThat(page.elements()).extracting(AvisVue::id).containsExactly(recent.id().valeur(), ancien.id().valeur());
        assertThat(page.total()).isEqualTo(2);
        assertThat(page.elements().getFirst().chemin()).isEqualTo("/alertes");
    }

    @Test
    default void doitPaginerLesAvis() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Avis ancien = emettre(locataire, TypeNotification.ALERTE_PORTEUR, 0);
        emettre(locataire, TypeNotification.ALERTE_PORTEUR, 1);

        // Act
        Page<AvisVue> page = lecture().avis(locataire, ALERTES, new Pagination(2, 1));

        // Assert
        assertThat(page.elements()).extracting(AvisVue::id).containsExactly(ancien.id().valeur());
        assertThat(page.totalPages()).isEqualTo(2);
    }

    @Test
    default void doitCompterLesNonLusApresUneLectureRepetee() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Avis lu = emettre(locataire, TypeNotification.ALERTE_PORTEUR, 0);
        emettre(locataire, TypeNotification.ALERTE_PORTEUR, 1);
        lectures().marquerLu(locataire, CONSEILLERE, lu.id(), T0.plusSeconds(600));

        // Act
        lectures().marquerLu(locataire, CONSEILLERE, lu.id(), T0.plusSeconds(700));

        // Assert
        assertThat(lecture().nonLus(locataire, ALERTES)).contains(1L);
        assertThat(lecture().avis(locataire, ALERTES, new Pagination(1, 10)).elements()).extracting(AvisVue::estLu)
                .containsExactly(false, true);
    }

    @Test
    default void doitGarderLesLecturesPropresAChaqueLecteur() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Avis emis = emettre(locataire, TypeNotification.ALERTE_PORTEUR, 0);

        // Act
        lectures().marquerLu(locataire, PILOTE, emis.id(), T0.plusSeconds(60));

        // Assert
        assertThat(lecture().nonLus(locataire, ALERTES)).contains(1L);
    }

    @Test
    default void doitToutMarquerLuJusquAuRepereSansJamaisLeReculer() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        emettre(locataire, TypeNotification.ALERTE_PORTEUR, 0);
        emettre(locataire, TypeNotification.ALERTE_PORTEUR, 5);
        Avis apres = emettre(locataire, TypeNotification.ALERTE_PORTEUR, 20);
        lectures().toutMarquerLu(locataire, CONSEILLERE, T0.plusSeconds(600));

        // Act
        lectures().toutMarquerLu(locataire, CONSEILLERE, T0.plusSeconds(60));

        // Assert
        assertThat(lecture().nonLus(locataire, ALERTES)).contains(1L);
        assertThat(lecture().avis(locataire, ALERTES, new Pagination(1, 10)).elements()).filteredOn(vue -> !vue.estLu())
                .extracting(AvisVue::id).containsExactly(apres.id().valeur());
    }

    @Test
    default void doitAvancerLeRepereAUneLectureUlterieure() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        emettre(locataire, TypeNotification.ALERTE_PORTEUR, 0);
        emettre(locataire, TypeNotification.ALERTE_PORTEUR, 10);
        lectures().toutMarquerLu(locataire, CONSEILLERE, T0.plusSeconds(300));

        // Act
        lectures().toutMarquerLu(locataire, CONSEILLERE, T0.plusSeconds(1200));

        // Assert
        assertThat(lecture().nonLus(locataire, ALERTES)).contains(0L);
    }
}
