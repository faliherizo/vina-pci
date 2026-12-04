package ca.vinaitsolution.pci.locataire.application;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.application.commande.PublierAvisArretCommande;
import ca.vinaitsolution.pci.locataire.application.commande.RetirerAvisArretCommande;
import ca.vinaitsolution.pci.locataire.application.commande.gestionnaire.PublierAvisArretGestionnaire;
import ca.vinaitsolution.pci.locataire.application.commande.gestionnaire.RetirerAvisArretGestionnaire;
import ca.vinaitsolution.pci.locataire.application.requete.LireArretsEnVigueurRequete;
import ca.vinaitsolution.pci.locataire.application.requete.ListerAvisArretRequete;
import ca.vinaitsolution.pci.locataire.application.requete.gestionnaire.LireArretsEnVigueurGestionnaire;
import ca.vinaitsolution.pci.locataire.application.requete.gestionnaire.ListerAvisArretGestionnaire;
import ca.vinaitsolution.pci.locataire.application.validator.AvisArretValidator;
import ca.vinaitsolution.pci.locataire.application.vue.ArretEnVigueurVue;
import ca.vinaitsolution.pci.locataire.application.vue.AvisArretVue;
import ca.vinaitsolution.pci.locataire.domaine.entite.AvisArret;
import ca.vinaitsolution.pci.locataire.domaine.entite.Locataire;
import ca.vinaitsolution.pci.locataire.domaine.exception.AvisArretIntrouvable;
import ca.vinaitsolution.pci.locataire.domaine.exception.PreavisArretInsuffisant;
import ca.vinaitsolution.pci.locataire.domaine.valeur.AvisArretId;
import ca.vinaitsolution.pci.locataire.domaine.valeur.CibleAvis;
import ca.vinaitsolution.pci.locataire.doublure.ArretFabrique;
import ca.vinaitsolution.pci.locataire.doublure.AvisArretMemoire;
import ca.vinaitsolution.pci.locataire.doublure.LocataireFabrique;
import ca.vinaitsolution.pci.locataire.doublure.LocataireRepositoryMemoire;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** ST-41 : publication (R-1 à R-4), bandeau du tenant (R-5) et retrait (R-6), sur les doublures. */
class ArretsApplicationTest {

    private static final Instant MAINTENANT = ArretFabrique.PUBLICATION;
    private static final Instant DEBUT = MAINTENANT.plus(Duration.ofHours(25));
    private static final Instant FIN = DEBUT.plus(Duration.ofHours(2));
    private static final AvisArretId ID = new AvisArretId(UUID.fromString("00000000-0000-4000-8000-0000000000a1"));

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
    private final AvisArretMemoire avis = new AvisArretMemoire();
    private final LocataireRepositoryMemoire locataires = new LocataireRepositoryMemoire();
    private final PublierAvisArretGestionnaire publication = new PublierAvisArretGestionnaire(new AvisArretValidator(locataires), avis,
            ID::valeur, horloge);
    private final RetirerAvisArretGestionnaire retrait = new RetirerAvisArretGestionnaire(avis, horloge);
    private final LireArretsEnVigueurGestionnaire bandeau = new LireArretsEnVigueurGestionnaire(avis, horloge);
    private final ListerAvisArretGestionnaire console = new ListerAvisArretGestionnaire(avis);

    private LocataireId inscrire() {
        Locataire locataire = LocataireFabrique.locataire(LocataireFabrique.codeUnique());
        locataires.ajouter(locataire);
        return locataire.id();
    }

    @Test
    void doitPublierUnAvisVisantDesTenantsInscrits() {
        // Arrange
        LocataireId tenant = inscrire();
        PublierAvisArretCommande commande = new PublierAvisArretCommande(DEBUT, FIN, " Mise à jour ", "Update", false,
                Arrays.asList(tenant.valeur(), null));

        // Act
        AvisArretId id = publication.traiter(commande);

        // Assert
        assertThat(id).isEqualTo(ID);
        AvisArret publie = avis.charger(ID).orElseThrow();
        assertThat(publie.contenu().cible()).isEqualTo(CibleAvis.designes(List.of(tenant)));
        assertThat(publie.contenu().message().francais()).isEqualTo("Mise à jour");
        assertThat(publie.publieLe()).isEqualTo(MAINTENANT);
    }

    @Test
    void doitPublierPourTousLesTenantsEnIgnorantLaListe() {
        // Arrange
        PublierAvisArretCommande commande = new PublierAvisArretCommande(DEBUT, FIN, "Arrêt", "Outage", true,
                List.of(UUID.randomUUID()));

        // Act
        publication.traiter(commande);

        // Assert
        assertThat(avis.charger(ID).orElseThrow().contenu().cible()).isEqualTo(CibleAvis.tous());
    }

    @Test
    void doitRefuserLaPublicationMoinsDe24HeuresAvantLeDebut() {
        // Arrange
        Instant tropTot = MAINTENANT.plus(Duration.ofHours(23));
        PublierAvisArretCommande commande = new PublierAvisArretCommande(tropTot, FIN, "Arrêt", "Outage", true, null);

        // Act & Assert
        assertThatExceptionOfType(PreavisArretInsuffisant.class).isThrownBy(() -> publication.traiter(commande));
    }

    @Test
    void doitRapporterToutesLesErreursDeSaisieEnUneFois() {
        // Arrange
        PublierAvisArretCommande commande = new PublierAvisArretCommande(null, null, null, " ", false, null);

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> publication.traiter(commande))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST).containsExactly(
                        new ErreurChamp("debut", "locataire.arret.date-obligatoire"),
                        new ErreurChamp("fin", "locataire.arret.date-obligatoire"),
                        new ErreurChamp("messageFr", "locataire.arret.message-invalide"),
                        new ErreurChamp("messageEn", "locataire.arret.message-invalide"),
                        new ErreurChamp("locataires", "locataire.arret.cible-vide"));
    }

    @Test
    void doitRefuserUnTenantVisePasInscrit() {
        // Arrange
        PublierAvisArretCommande commande = new PublierAvisArretCommande(DEBUT, FIN, "Arrêt", "Outage", false,
                List.of(inscrire().valeur(), UUID.randomUUID()));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> publication.traiter(commande))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("locataires", "locataire.arret.locataire-inconnu"));
    }

    @Test
    void doitMontrerLAvisPublieAuBandeauDuTenantVise() {
        // Arrange
        LocataireId tenant = inscrire();
        publication.traiter(new PublierAvisArretCommande(DEBUT, FIN, "Arrêt", "Outage", false, List.of(tenant.valeur())));

        // Act
        List<ArretEnVigueurVue> vues = bandeau.traiter(new LireArretsEnVigueurRequete(tenant));

        // Assert
        assertThat(vues).containsExactly(new ArretEnVigueurVue(ID.valeur(), DEBUT, FIN, "Arrêt", "Outage"));
        assertThat(bandeau.traiter(new LireArretsEnVigueurRequete(inscrire()))).isEmpty();
    }

    @Test
    void doitRetirerUnAvisQuiDisparaitDuBandeau() {
        // Arrange
        LocataireId tenant = inscrire();
        publication.traiter(new PublierAvisArretCommande(DEBUT, FIN, "Arrêt", "Outage", true, null));

        // Act
        retrait.traiter(new RetirerAvisArretCommande(ID));

        // Assert
        assertThat(bandeau.traiter(new LireArretsEnVigueurRequete(tenant))).isEmpty();
        assertThat(avis.charger(ID).orElseThrow().retireLe()).contains(MAINTENANT);
    }

    @Test
    void doitSignalerUnAvisIntrouvable() {
        // Arrange
        RetirerAvisArretCommande commande = new RetirerAvisArretCommande(ID);

        // Act & Assert
        assertThatExceptionOfType(AvisArretIntrouvable.class).isThrownBy(() -> retrait.traiter(commande));
    }

    @Test
    void doitListerLesAvisPourLaConsole() {
        // Arrange
        publication.traiter(new PublierAvisArretCommande(DEBUT, FIN, "Arrêt", "Outage", true, null));

        // Act
        Page<AvisArretVue> page = console.traiter(new ListerAvisArretRequete(new Pagination(1, 20)));

        // Assert
        assertThat(page.total()).isEqualTo(1);
        assertThat(page.elements()).extracting(AvisArretVue::id).containsExactly(ID.valeur());
    }
}
