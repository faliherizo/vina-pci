package ca.vinaitsolution.pci.eclosion.infrastructure.sqlserver;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.eclosion.application.port.EclosionLecture;
import ca.vinaitsolution.pci.eclosion.application.vue.EclosionVue;
import ca.vinaitsolution.pci.eclosion.domaine.entite.Eclosion;
import ca.vinaitsolution.pci.eclosion.domaine.port.EclosionRepository;
import ca.vinaitsolution.pci.eclosion.domaine.port.ParametresEclosionRepository;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.CasRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.Cloture;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.eclosion.doublure.EclosionFabrique;
import ca.vinaitsolution.pci.eclosion.doublure.EclosionRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Contrat et lectures des éclosions sur SQL Server (ST-70 d) : registre visible par portée, rattachements, verrou de ligne. */
class EclosionSqlServerTest extends IntegrationSqlServer implements EclosionRepositoryContrat {

    private static final Pagination PREMIERE = new Pagination(1, 20);

    @Autowired
    private EclosionRepository eclosions;

    @Autowired
    private ParametresEclosionRepository parametres;

    @Autowired
    private EclosionLecture lecture;

    @Override
    public EclosionRepository eclosions() {
        return eclosions;
    }

    @Override
    public ParametresEclosionRepository parametres() {
        return parametres;
    }

    @Test
    void doitFiltrerLeRegistreParLieuVisibleEtParOuverture() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Eclosion ouverte = EclosionFabrique.eclosion(locataire);
        Eclosion cloturee = EclosionFabrique.eclosion(locataire);
        cloturee.cloturer(new Cloture(LocalDate.parse("2026-03-10"), EclosionFabrique.CONSEILLERE), Optional.empty());
        eclosions.ajouter(ouverte);
        eclosions.ajouter(cloturee);
        Optional<Set<InstallationRef>> hull = Optional.of(Set.of(EclosionFabrique.HULL));
        Optional<Set<InstallationRef>> gatineau = Optional.of(Set.of(EclosionFabrique.GATINEAU));

        // Act
        List<Long> totaux = List.of(total(locataire, Optional.empty(), false), total(locataire, Optional.empty(), true),
                total(locataire, hull, false), total(locataire, hull, true), total(locataire, gatineau, false),
                total(locataire, Optional.of(Set.of()), false));

        // Assert
        assertThat(totaux).containsExactly(2L, 1L, 2L, 1L, 0L, 0L);
    }

    @Test
    void doitRendreLaLigneDuRegistreAvecSesCas() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Eclosion eclosion = EclosionFabrique.eclosion(locataire);
        eclosion.rattacher(EclosionFabrique.rattachement(new CasRef(UUID.randomUUID())));
        eclosions.ajouter(eclosion);

        // Act
        Page<EclosionVue> page = lecture.eclosions(locataire, new EclosionLecture.FiltreEclosions(Optional.empty(), false), PREMIERE);

        // Assert
        assertThat(page.elements()).singleElement().satisfies(vue -> {
            assertThat(vue.numero()).isEqualTo(eclosion.ouverture().numero().valeur());
            assertThat(vue.nombreCas()).isEqualTo(1);
            assertThat(vue.lieux()).containsExactly(EclosionFabrique.HULL.valeur());
            assertThat(vue.classement().agentId()).contains(EclosionFabrique.NOROVIRUS.valeur());
            assertThat(vue.periode().fin()).isEmpty();
        });
    }

    private long total(LocataireId locataire, Optional<Set<InstallationRef>> visibles, boolean estOuverte) {
        return lecture.eclosions(locataire, new EclosionLecture.FiltreEclosions(visibles, estOuverte), PREMIERE).total();
    }
}
