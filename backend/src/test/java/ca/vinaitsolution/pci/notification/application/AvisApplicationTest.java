package ca.vinaitsolution.pci.notification.application;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.ResolutionPermissions;
import ca.vinaitsolution.pci.commun.application.vue.PermissionsEffectivesVue;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.notification.application.commande.DefinirParametresNotificationCommande;
import ca.vinaitsolution.pci.notification.application.commande.MarquerAvisLuCommande;
import ca.vinaitsolution.pci.notification.application.commande.PreparerNotificationsCommande;
import ca.vinaitsolution.pci.notification.application.commande.ToutMarquerLuCommande;
import ca.vinaitsolution.pci.notification.application.commande.gestionnaire.DefinirParametresNotificationGestionnaire;
import ca.vinaitsolution.pci.notification.application.commande.gestionnaire.EmettreAvisGestionnaire;
import ca.vinaitsolution.pci.notification.application.commande.gestionnaire.MarquerAvisLuGestionnaire;
import ca.vinaitsolution.pci.notification.application.commande.gestionnaire.PreparerNotificationsGestionnaire;
import ca.vinaitsolution.pci.notification.application.commande.gestionnaire.SignalerEvenementGestionnaire;
import ca.vinaitsolution.pci.notification.application.commande.gestionnaire.ToutMarquerLuGestionnaire;
import ca.vinaitsolution.pci.notification.application.requete.CompterAvisNonLusRequete;
import ca.vinaitsolution.pci.notification.application.requete.LireParametresNotificationRequete;
import ca.vinaitsolution.pci.notification.application.requete.ListerAvisRequete;
import ca.vinaitsolution.pci.notification.application.requete.gestionnaire.LireParametresNotificationGestionnaire;
import ca.vinaitsolution.pci.notification.application.requete.gestionnaire.ListerAvisGestionnaire;
import ca.vinaitsolution.pci.notification.application.vue.AvisVue;
import ca.vinaitsolution.pci.notification.application.vue.ParametresNotificationVue;
import ca.vinaitsolution.pci.notification.domaine.entite.Destinataires;
import ca.vinaitsolution.pci.notification.domaine.entite.ParametresNotification;
import ca.vinaitsolution.pci.notification.domaine.exception.AvisIntrouvable;
import ca.vinaitsolution.pci.notification.domaine.valeur.AdresseCourriel;
import ca.vinaitsolution.pci.notification.domaine.valeur.AvisId;
import ca.vinaitsolution.pci.notification.domaine.valeur.TypeNotification;
import ca.vinaitsolution.pci.notification.doublure.AvisMemoire;
import ca.vinaitsolution.pci.notification.doublure.DestinatairesMemoire;
import ca.vinaitsolution.pci.notification.doublure.NotificationMemoire;
import ca.vinaitsolution.pci.notification.doublure.ParametresNotificationMemoire;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.tuple;

/** Avis dans l'application, lecture et canal courriel du tenant (ST-32, R-1 à R-5), sur doublures. */
class AvisApplicationTest {

    private static final Instant MAINTENANT = Instant.parse("2026-12-04T10:00:00Z");
    private static final Acteur CONSEILLERE = new Acteur("conseillere-1");
    private static final Acteur SANS_DROIT = new Acteur("sans-droit");
    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final AvisMemoire avis = new AvisMemoire();
    private final DestinatairesMemoire destinataires = new DestinatairesMemoire();
    private final NotificationMemoire courriels = new NotificationMemoire();
    private final ParametresNotificationMemoire parametres = new ParametresNotificationMemoire();
    private final GenerateurIdentifiant generateur = UUID::randomUUID;
    private final Horloge horloge = new Horloge() {
        @Override
        public Instant maintenant() {
            return MAINTENANT;
        }

        @Override
        public LocalDate aujourdhui() {
            return LocalDate.ofInstant(MAINTENANT, ZoneOffset.UTC);
        }
    };
    /** La conseillère voit les alertes porteurs ; l'autre utilisateur n'a aucune permission de vue. */
    private final ResolutionPermissions permissions = (tenant, sujet) -> CONSEILLERE.sujet().equals(sujet)
            ? new PermissionsEffectivesVue(Set.of("alerte.lire"), Map.of()) : PermissionsEffectivesVue.aucune();
    private final SignalerEvenementGestionnaire signaler = new SignalerEvenementGestionnaire(
            new EmettreAvisGestionnaire(avis, generateur, horloge),
            new PreparerNotificationsGestionnaire(destinataires, courriels, generateur, horloge), parametres);
    private final ListerAvisGestionnaire liste = new ListerAvisGestionnaire(avis, permissions);

    @BeforeEach
    void designerUnDestinataire() {
        destinataires.enregistrer(new Destinataires(locataire, Map.of(TypeNotification.ALERTE_PORTEUR,
                Set.of(new AdresseCourriel("pci@exemple.ca")))));
    }

    @Test
    void doitEmettreLAvisEtPreparerLesCourrielsDUnEvenement() {
        // Act
        int prepares = signaler.traiter(new PreparerNotificationsCommande(locataire, TypeNotification.ALERTE_PORTEUR.name()));

        // Assert
        assertThat(prepares).isEqualTo(1);
        assertThat(lister(CONSEILLERE).elements()).extracting(AvisVue::type, AvisVue::emisLe, AvisVue::estLu)
                .containsExactly(tuple("ALERTE_PORTEUR", MAINTENANT, false));
    }

    @Test
    void doitRendreLIdentifiantDeLAvisEmis() {
        // Act
        AvisId id = new EmettreAvisGestionnaire(avis, generateur, horloge).traiter(new PreparerNotificationsCommande(locataire,
                TypeNotification.ALERTE_PORTEUR.name()));

        // Assert
        assertThat(lister(CONSEILLERE).elements()).extracting(AvisVue::id).containsExactly(id.valeur());
    }

    @Test
    void doitEmettreLAvisSansCourrielQuandLeTenantADesactiveLeCanal() {
        // Arrange
        parametres.enregistrer(new ParametresNotification(locataire, false));

        // Act
        int prepares = signaler.traiter(new PreparerNotificationsCommande(locataire, TypeNotification.ALERTE_PORTEUR.name()));

        // Assert
        assertThat(prepares).isZero();
        assertThat(courriels.enAttente(locataire, 10)).isEmpty();
        assertThat(compter(CONSEILLERE)).isEqualTo(1);
    }

    @Test
    void doitTaireLesAvisDesTypesNonPermis() {
        // Arrange
        signaler.traiter(new PreparerNotificationsCommande(locataire, TypeNotification.COMPLICATION.name()));

        // Act
        Page<AvisVue> page = lister(CONSEILLERE);

        // Assert
        assertThat(page.elements()).isEmpty();
        assertThat(compter(CONSEILLERE)).isZero();
    }

    @Test
    void doitNeRienLireSansAucunePermissionDeVue() {
        // Arrange
        signaler.traiter(new PreparerNotificationsCommande(locataire, TypeNotification.ALERTE_PORTEUR.name()));

        // Act
        Page<AvisVue> page = lister(SANS_DROIT);

        // Assert
        assertThat(page.total()).isZero();
        assertThat(page.page()).isEqualTo(1);
        assertThat(compter(SANS_DROIT)).isZero();
    }

    @Test
    void doitMarquerUnAvisVisibleCommeLu() {
        // Arrange
        signaler.traiter(new PreparerNotificationsCommande(locataire, TypeNotification.ALERTE_PORTEUR.name()));
        AvisId id = new AvisId(lister(CONSEILLERE).elements().getFirst().id());

        // Act
        marquer().traiter(new MarquerAvisLuCommande(locataire, CONSEILLERE, id));

        // Assert
        assertThat(compter(CONSEILLERE)).isZero();
    }

    @Test
    void doitTaireLaLectureDUnAvisNonPermis() {
        // Arrange
        signaler.traiter(new PreparerNotificationsCommande(locataire, TypeNotification.ALERTE_PORTEUR.name()));
        MarquerAvisLuCommande commande = new MarquerAvisLuCommande(locataire, SANS_DROIT,
                new AvisId(lister(CONSEILLERE).elements().getFirst().id()));

        // Act & Assert
        assertThatExceptionOfType(AvisIntrouvable.class).isThrownBy(() -> marquer().traiter(commande));
    }

    @Test
    void doitTaireLaLectureDUnAvisInconnu() {
        // Arrange
        MarquerAvisLuCommande commande = new MarquerAvisLuCommande(locataire, CONSEILLERE, new AvisId(UUID.randomUUID()));

        // Act & Assert
        assertThatExceptionOfType(AvisIntrouvable.class).isThrownBy(() -> marquer().traiter(commande));
    }

    @Test
    void doitToutMarquerCommeLuPourLeLecteur() {
        // Arrange
        signaler.traiter(new PreparerNotificationsCommande(locataire, TypeNotification.ALERTE_PORTEUR.name()));
        signaler.traiter(new PreparerNotificationsCommande(locataire, TypeNotification.ALERTE_PORTEUR.name()));

        // Act
        new ToutMarquerLuGestionnaire(avis, horloge).traiter(new ToutMarquerLuCommande(locataire, CONSEILLERE));

        // Assert
        assertThat(compter(CONSEILLERE)).isZero();
    }

    @Test
    void doitDefinirEtRelireLeCanalCourriel() {
        // Arrange
        new DefinirParametresNotificationGestionnaire(parametres).traiter(new DefinirParametresNotificationCommande(locataire, false));

        // Act
        ParametresNotificationVue vue = new LireParametresNotificationGestionnaire(parametres)
                .traiter(new LireParametresNotificationRequete(locataire)).orElseThrow();

        // Assert
        assertThat(vue.estCourrielActif()).isFalse();
    }

    private MarquerAvisLuGestionnaire marquer() {
        return new MarquerAvisLuGestionnaire(avis, avis, permissions, horloge);
    }

    private Page<AvisVue> lister(Acteur lecteur) {
        return liste.traiter(new ListerAvisRequete(locataire, lecteur, new Pagination(1, 20)));
    }

    private long compter(Acteur lecteur) {
        return liste.compter(new CompterAvisNonLusRequete(locataire, lecteur)).orElseThrow();
    }
}
