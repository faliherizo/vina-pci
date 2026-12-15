package ca.vinaitsolution.pci.extraction.application;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.extraction.application.commande.CreerCompteOdbcCommande;
import ca.vinaitsolution.pci.extraction.application.commande.RattacherIdentiteEntraCommande;
import ca.vinaitsolution.pci.extraction.application.commande.RenouvelerCompteOdbcCommande;
import ca.vinaitsolution.pci.extraction.application.commande.RevoquerCompteOdbcCommande;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.CreerCompteOdbcGestionnaire;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.RattacherIdentiteEntraGestionnaire;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.RenouvelerCompteOdbcGestionnaire;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.RevoquerCompteOdbcGestionnaire;
import ca.vinaitsolution.pci.extraction.application.requete.ListerComptesOdbcRequete;
import ca.vinaitsolution.pci.extraction.application.requete.gestionnaire.ListerComptesOdbcGestionnaire;
import ca.vinaitsolution.pci.extraction.application.vue.CompteOdbcEmisVue;
import ca.vinaitsolution.pci.extraction.application.vue.ComptesOdbcVue;
import ca.vinaitsolution.pci.extraction.application.vue.PointAccesOdbcVue;
import ca.vinaitsolution.pci.extraction.domaine.exception.CompteOdbcIntrouvable;
import ca.vinaitsolution.pci.extraction.domaine.exception.IdentiteEntraDejaRattachee;
import ca.vinaitsolution.pci.extraction.domaine.exception.ModeCompteOdbcNonOffert;
import ca.vinaitsolution.pci.extraction.domaine.exception.PlafondComptesOdbcAtteint;
import ca.vinaitsolution.pci.extraction.domaine.exception.RenouvellementSansMotDePasse;
import ca.vinaitsolution.pci.extraction.domaine.valeur.ModeCompteOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.ModesComptesOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.MotDePasseOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.NomCompteOdbc;
import ca.vinaitsolution.pci.extraction.doublure.ComptesOdbcMemoire;
import ca.vinaitsolution.pci.extraction.doublure.GenerateurCompteOdbcFixe;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;

/** Création, rattachement Entra (ST-77), rotation, révocation et liste des comptes ODBC du tenant (ST-74, ADR 0064). */
class GestionnairesComptesOdbcTest {

    private static final Acteur PILOTE = new Acteur("pilote-1");
    private static final PointAccesOdbcVue POINT_ACCES = new PointAccesOdbcVue("bd.exemple.local", 5432, "pci");
    private static final ModesComptesOdbc DEUX_MODES = new ModesComptesOdbc(Set.of(ModeCompteOdbc.MOT_DE_PASSE, ModeCompteOdbc.ENTRA));
    private static final String ANALYSTE = "analyste@organisme.ca";
    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final ComptesOdbcMemoire comptes = new ComptesOdbcMemoire();
    private final GenerateurCompteOdbcFixe generateur = new GenerateurCompteOdbcFixe();
    private final CreerCompteOdbcGestionnaire creation = new CreerCompteOdbcGestionnaire(comptes, comptes, generateur, DEUX_MODES);
    private final RattacherIdentiteEntraGestionnaire rattachement = new RattacherIdentiteEntraGestionnaire(comptes, comptes, DEUX_MODES);
    private final RenouvelerCompteOdbcGestionnaire renouvellement = new RenouvelerCompteOdbcGestionnaire(comptes, comptes, generateur);
    private final RevoquerCompteOdbcGestionnaire revocation = new RevoquerCompteOdbcGestionnaire(comptes, comptes);
    private final ListerComptesOdbcGestionnaire liste = new ListerComptesOdbcGestionnaire(comptes, POINT_ACCES, DEUX_MODES);

    @Test
    void doitRemettreLeNomEtLeMotDePasseDuCompteCree() {
        // Act
        CompteOdbcEmisVue emis = creation.traiter(new CreerCompteOdbcCommande(locataire, Optional.of(" Power BI "), PILOTE));

        // Assert
        assertThat(emis.valeur()).isEqualTo("odbc_0000000000000001");
        assertThat(emis.motDePasse()).isEqualTo("mot-de-passe-1");
        assertThat(comptes.actifs(locataire)).singleElement().satisfies(compte -> {
            assertThat(compte.libelle()).isEqualTo("Power BI");
            assertThat(compte.creePar()).isEqualTo(PILOTE.sujet());
        });
    }

    @Test
    void doitMasquerLeMotDePasseDuCompteEmis() {
        // Arrange
        CompteOdbcEmisVue emis = creation.traiter(new CreerCompteOdbcCommande(locataire, Optional.of("Excel"), PILOTE));

        // Act
        String texte = emis.toString();

        // Assert
        assertThat(texte).contains(emis.valeur()).doesNotContain(emis.motDePasse());
    }

    @Test
    void doitExigerUnLibelle() {
        // Act & Assert
        assertThatThrownBy(() -> creation.traiter(new CreerCompteOdbcCommande(locataire, Optional.empty(), PILOTE)))
                .isInstanceOf(ValidationEchouee.class);
    }

    @Test
    void doitRefuserUnCompteAuDelaDuPlafond() {
        // Arrange
        IntStream.range(0, PlafondComptesOdbcAtteint.MAXIMUM)
                .forEach(rang -> creation.traiter(new CreerCompteOdbcCommande(locataire, Optional.of("Compte " + rang), PILOTE)));

        // Act & Assert
        assertThatThrownBy(() -> creation.traiter(new CreerCompteOdbcCommande(locataire, Optional.of("De trop"), PILOTE)))
                .isInstanceOf(PlafondComptesOdbcAtteint.class);
    }

    @Test
    void doitRemplacerLeMotDePasseAuRenouvellement() {
        // Arrange
        CompteOdbcEmisVue emis = creation.traiter(new CreerCompteOdbcCommande(locataire, Optional.of("Excel"), PILOTE));
        NomCompteOdbc nom = new NomCompteOdbc(emis.valeur());

        // Act
        CompteOdbcEmisVue renouvele = renouvellement.traiter(new RenouvelerCompteOdbcCommande(locataire, nom, PILOTE));

        // Assert
        assertThat(renouvele.valeur()).isEqualTo(emis.valeur());
        assertThat(renouvele.motDePasse()).isEqualTo("mot-de-passe-2");
        assertThat(comptes.motDePasse(emis.valeur())).contains(new MotDePasseOdbc("mot-de-passe-2"));
    }

    @Test
    void doitRefuserDeRenouvelerLeCompteDUnAutreTenant() {
        // Arrange
        CompteOdbcEmisVue emis = creation.traiter(new CreerCompteOdbcCommande(locataire, Optional.of("Excel"), PILOTE));
        LocataireId autre = new LocataireId(UUID.randomUUID());

        // Act & Assert
        assertThatThrownBy(() -> renouvellement.traiter(new RenouvelerCompteOdbcCommande(autre, new NomCompteOdbc(emis.valeur()), PILOTE)))
                .isInstanceOf(CompteOdbcIntrouvable.class);
    }

    @Test
    void doitRevoquerUnCompteActif() {
        // Arrange
        CompteOdbcEmisVue emis = creation.traiter(new CreerCompteOdbcCommande(locataire, Optional.of("Excel"), PILOTE));

        // Act
        revocation.traiter(new RevoquerCompteOdbcCommande(locataire, new NomCompteOdbc(emis.valeur()), PILOTE));

        // Assert
        assertThat(comptes.actifs(locataire)).isEmpty();
        assertThat(comptes.motDePasse(emis.valeur())).isEmpty();
    }

    @Test
    void doitRefuserDeRevoquerUnCompteInconnu() {
        // Arrange
        NomCompteOdbc inconnu = new NomCompteOdbc("odbc_ffffffffffffffff");

        // Act & Assert
        assertThatThrownBy(() -> revocation.traiter(new RevoquerCompteOdbcCommande(locataire, inconnu, PILOTE)))
                .isInstanceOf(CompteOdbcIntrouvable.class);
    }

    @Test
    void doitListerLesComptesAvecLePointDAccesEtLePlafond() {
        // Arrange
        creation.traiter(new CreerCompteOdbcCommande(locataire, Optional.of("Excel"), PILOTE));

        // Act
        ComptesOdbcVue vue = liste.traiter(new ListerComptesOdbcRequete(locataire));

        // Assert
        assertThat(vue.comptes()).hasSize(1);
        assertThat(vue.pointAcces()).isEqualTo(POINT_ACCES);
        assertThat(vue.plafond()).isEqualTo(PlafondComptesOdbcAtteint.MAXIMUM);
        assertThat(vue.modesOfferts()).containsExactlyInAnyOrder(ModeCompteOdbc.MOT_DE_PASSE, ModeCompteOdbc.ENTRA);
    }

    @Test
    void doitRattacherUneIdentiteEntraSansRemettreDeSecret() {
        // Act
        String nom = rattachement.traiter(rattacher(" " + ANALYSTE + " ", "Power BI de la direction")).valeur();

        // Assert
        assertThat(nom).isEqualTo(ANALYSTE);
        assertThat(comptes.actifs(locataire)).singleElement().satisfies(compte -> {
            assertThat(compte.mode()).isEqualTo(ModeCompteOdbc.ENTRA);
            assertThat(compte.libelle()).isEqualTo("Power BI de la direction");
            assertThat(compte.creePar()).isEqualTo(PILOTE.sujet());
        });
        assertThat(comptes.motDePasse(ANALYSTE)).isEmpty();
    }

    @Test
    void doitRefuserUneIdentiteHorsMotifAvantToutAppelALaBase() {
        // Act
        Throwable erreur = catchThrowable(() -> rattachement.traiter(rattacher("analyste]; DROP USER x; --", "Excel")));

        // Assert
        assertThat(erreur).isInstanceOf(ValidationEchouee.class);
        assertThat(comptes.actifs(locataire)).isEmpty();
    }

    @Test
    void doitExigerUnLibelleAuRattachement() {
        // Act & Assert
        assertThatThrownBy(() -> rattachement.traiter(new RattacherIdentiteEntraCommande(locataire, Optional.of(ANALYSTE), Optional.empty(),
                PILOTE))).isInstanceOf(ValidationEchouee.class);
    }

    @Test
    void doitRefuserLeRattachementQuandLInstallationNOffrePasEntra() {
        // Arrange
        RattacherIdentiteEntraGestionnaire sansEntra = new RattacherIdentiteEntraGestionnaire(comptes, comptes,
                new ModesComptesOdbc(Set.of(ModeCompteOdbc.MOT_DE_PASSE)));

        // Act
        Throwable erreur = catchThrowable(() -> sansEntra.traiter(rattacher(ANALYSTE, "Excel")));

        // Assert
        assertThat(erreur).isInstanceOf(ModeCompteOdbcNonOffert.class);
        assertThat(comptes.actifs(locataire)).isEmpty();
    }

    @Test
    void doitRefuserLaCreationAMotDePasseQuandLInstallationNOffreQueEntra() {
        // Arrange
        CreerCompteOdbcGestionnaire entraSeul = new CreerCompteOdbcGestionnaire(comptes, comptes, generateur,
                new ModesComptesOdbc(Set.of(ModeCompteOdbc.ENTRA)));

        // Act & Assert
        assertThatThrownBy(() -> entraSeul.traiter(new CreerCompteOdbcCommande(locataire, Optional.of("Excel"), PILOTE)))
                .isInstanceOf(ModeCompteOdbcNonOffert.class);
    }

    @Test
    void doitRefuserUnRattachementAuDelaDuPlafond() {
        // Arrange
        IntStream.range(0, PlafondComptesOdbcAtteint.MAXIMUM)
                .forEach(rang -> rattachement.traiter(rattacher("analyste" + rang + "@organisme.ca", "Compte " + rang)));

        // Act & Assert
        assertThatThrownBy(() -> rattachement.traiter(rattacher(ANALYSTE, "De trop"))).isInstanceOf(PlafondComptesOdbcAtteint.class);
    }

    @Test
    void doitRefuserUneIdentiteDejaRattacheeAUnAutreTenant() {
        // Arrange
        rattachement.traiter(rattacher(ANALYSTE, "Excel"));
        LocataireId autre = new LocataireId(UUID.randomUUID());

        // Act & Assert
        assertThatThrownBy(() -> rattachement.traiter(new RattacherIdentiteEntraCommande(autre, Optional.of(ANALYSTE), Optional.of("Excel"),
                PILOTE))).isInstanceOf(IdentiteEntraDejaRattachee.class);
    }

    @Test
    void doitRefuserDeRenouvelerUnCompteEntra() {
        // Arrange
        rattachement.traiter(rattacher(ANALYSTE, "Excel"));

        // Act & Assert
        assertThatThrownBy(() -> renouvellement.traiter(new RenouvelerCompteOdbcCommande(locataire, new NomCompteOdbc(ANALYSTE), PILOTE)))
                .isInstanceOf(RenouvellementSansMotDePasse.class);
    }

    @Test
    void doitRevoquerUnCompteEntra() {
        // Arrange
        rattachement.traiter(rattacher(ANALYSTE, "Excel"));

        // Act
        revocation.traiter(new RevoquerCompteOdbcCommande(locataire, new NomCompteOdbc(ANALYSTE), PILOTE));

        // Assert
        assertThat(comptes.actifs(locataire)).isEmpty();
    }

    private RattacherIdentiteEntraCommande rattacher(String identite, String libelle) {
        return new RattacherIdentiteEntraCommande(locataire, Optional.of(identite), Optional.of(libelle), PILOTE);
    }
}
