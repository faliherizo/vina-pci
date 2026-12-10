package ca.vinaitsolution.pci.locataire.doublure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.application.critere.CriteresRegistre;
import ca.vinaitsolution.pci.locataire.application.port.EtatsLocatairesLecture;
import ca.vinaitsolution.pci.locataire.application.port.LocataireLecture;
import ca.vinaitsolution.pci.locataire.application.vue.EtatLocataireVue;
import ca.vinaitsolution.pci.locataire.application.vue.LocataireVue;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Contrat du registre des tenants vu par la console (ST-65, CA-1, CA-2), exécuté contre la doublure et contre PostgreSQL (LSP). Le
 * registre réel est partagé par tous les tests : chaque cas ne regarde que les tenants qu'il a inscrits, repérés par un code unique.
 */
public interface RegistreLocatairesContrat {

    LocataireLecture lecture();

    EtatsLocatairesLecture etats();

    /** Inscrit un tenant de ce code et de ce nom, suspendu ou non, ces modules désactivés ; rend son identifiant. */
    LocataireId inscrire(String code, String nom, boolean estActif, Set<String> inactifs);

    private Page<LocataireVue> chercher(String recherche, Optional<CriteresRegistre.Statut> statut, Pagination pagination) {
        return lecture().lister(pagination, new CriteresRegistre(Optional.of(recherche), statut));
    }

    /** Tous les états, page après page (le registre réel peut dépasser une page). */
    private List<EtatLocataireVue> tousLesEtats() {
        List<EtatLocataireVue> tous = new ArrayList<>();
        Page<EtatLocataireVue> lot;
        int rang = 1;
        do {
            lot = etats().etats(new Pagination(rang++, Pagination.TAILLE_MAXIMALE));
            tous.addAll(lot.elements());
        } while (lot.page() < lot.totalPages());
        return tous;
    }

    private static Pagination premierePage() {
        return new Pagination(1, Pagination.TAILLE_MAXIMALE);
    }

    @Test
    default void doitRendreLEtatDeChaqueTenantTrieParCode() {
        // Arrange
        String prefixe = LocataireFabrique.codeUnique();
        LocataireId suspendu = inscrire(prefixe + "-b", "Centre B", false, Set.of("alerte"));
        LocataireId actif = inscrire(prefixe + "-a", "Centre A", true, Set.of());

        // Act
        List<EtatLocataireVue> lus = tousLesEtats().stream().filter(etat -> etat.code().startsWith(prefixe)).toList();

        // Assert
        assertThat(lus).containsExactly(new EtatLocataireVue(actif.valeur(), prefixe + "-a", "Centre A", true, Set.of()),
                new EtatLocataireVue(suspendu.valeur(), prefixe + "-b", "Centre B", false, Set.of("alerte")));
    }

    @Test
    default void doitChercherSansCasseDansLeCodeEtDansLeNom() {
        // Arrange
        String prefixe = LocataireFabrique.codeUnique();
        LocataireId parCode = inscrire(prefixe + "-a", "Centre A", true, Set.of());
        LocataireId parNom = inscrire(LocataireFabrique.codeUnique(), "Hôpital " + prefixe.toUpperCase(), true, Set.of());

        // Act
        Page<LocataireVue> page = chercher(" " + prefixe.toUpperCase() + " ", Optional.empty(), premierePage());

        // Assert
        assertThat(page.elements()).extracting(LocataireVue::id).containsExactlyInAnyOrder(parCode.valeur(), parNom.valeur());
        assertThat(page.total()).isEqualTo(2);
    }

    @Test
    default void doitPrendreLesCaracteresSpeciauxLitteralement() {
        // Arrange
        String jeton = LocataireFabrique.codeUnique();
        LocataireId special = inscrire(LocataireFabrique.codeUnique(), "Taux " + jeton + "%_\\ atteint", true, Set.of());

        // Act
        Page<LocataireVue> litteral = chercher(jeton + "%_\\", Optional.empty(), premierePage());

        // Assert
        assertThat(litteral.elements()).extracting(LocataireVue::id).containsExactly(special.valeur());
    }

    @Test
    default void doitRefuserLesJokersDansLaRecherche() {
        // Arrange
        String jeton = LocataireFabrique.codeUnique();
        inscrire(LocataireFabrique.codeUnique(), "Taux " + jeton + "%_ atteint", true, Set.of());

        // Act
        Page<LocataireVue> joker = chercher(jeton + "__", Optional.empty(), premierePage());

        // Assert
        assertThat(joker.total()).isZero();
    }

    @Test
    default void doitFiltrerParStatutEtPaginerLaListeFiltree() {
        // Arrange
        String prefixe = LocataireFabrique.codeUnique();
        inscrire(prefixe + "-a", "Centre A", true, Set.of());
        inscrire(prefixe + "-b", "Centre B", false, Set.of());
        LocataireId c = inscrire(prefixe + "-c", "Centre C", false, Set.of());

        // Act
        Page<LocataireVue> suspendus = chercher(prefixe, Optional.of(CriteresRegistre.Statut.SUSPENDU), new Pagination(2, 1));

        // Assert
        assertThat(suspendus.elements()).extracting(LocataireVue::id).containsExactly(c.valeur());
        assertThat(suspendus.total()).isEqualTo(2);
    }

    @Test
    default void doitNeRetenirQueLesTenantsActifs() {
        // Arrange
        String prefixe = LocataireFabrique.codeUnique();
        inscrire(prefixe + "-a", "Centre A", true, Set.of());
        inscrire(prefixe + "-b", "Centre B", false, Set.of());

        // Act
        Page<LocataireVue> actifs = chercher(prefixe, Optional.of(CriteresRegistre.Statut.ACTIF), premierePage());

        // Assert
        assertThat(actifs.elements()).extracting(LocataireVue::code).containsExactly(prefixe + "-a");
    }
}
