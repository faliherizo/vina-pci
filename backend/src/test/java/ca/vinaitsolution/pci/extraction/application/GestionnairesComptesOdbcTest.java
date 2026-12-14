package ca.vinaitsolution.pci.extraction.application;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.extraction.application.commande.CreerCompteOdbcCommande;
import ca.vinaitsolution.pci.extraction.application.commande.RenouvelerCompteOdbcCommande;
import ca.vinaitsolution.pci.extraction.application.commande.RevoquerCompteOdbcCommande;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.CreerCompteOdbcGestionnaire;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.RenouvelerCompteOdbcGestionnaire;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.RevoquerCompteOdbcGestionnaire;
import ca.vinaitsolution.pci.extraction.application.requete.ListerComptesOdbcRequete;
import ca.vinaitsolution.pci.extraction.application.requete.gestionnaire.ListerComptesOdbcGestionnaire;
import ca.vinaitsolution.pci.extraction.application.vue.CompteOdbcEmisVue;
import ca.vinaitsolution.pci.extraction.application.vue.ComptesOdbcVue;
import ca.vinaitsolution.pci.extraction.application.vue.PointAccesOdbcVue;
import ca.vinaitsolution.pci.extraction.domaine.exception.CompteOdbcIntrouvable;
import ca.vinaitsolution.pci.extraction.domaine.exception.PlafondComptesOdbcAtteint;
import ca.vinaitsolution.pci.extraction.domaine.valeur.MotDePasseOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.NomCompteOdbc;
import ca.vinaitsolution.pci.extraction.doublure.ComptesOdbcMemoire;
import ca.vinaitsolution.pci.extraction.doublure.GenerateurCompteOdbcFixe;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Création, rotation, révocation et liste des comptes ODBC du tenant (ST-74, ADR 0064). */
class GestionnairesComptesOdbcTest {

    private static final Acteur PILOTE = new Acteur("pilote-1");
    private static final PointAccesOdbcVue POINT_ACCES = new PointAccesOdbcVue("bd.exemple.local", 5432, "pci");
    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final ComptesOdbcMemoire comptes = new ComptesOdbcMemoire();
    private final GenerateurCompteOdbcFixe generateur = new GenerateurCompteOdbcFixe();
    private final CreerCompteOdbcGestionnaire creation = new CreerCompteOdbcGestionnaire(comptes, comptes, generateur);
    private final RenouvelerCompteOdbcGestionnaire renouvellement = new RenouvelerCompteOdbcGestionnaire(comptes, comptes, generateur);
    private final RevoquerCompteOdbcGestionnaire revocation = new RevoquerCompteOdbcGestionnaire(comptes, comptes);
    private final ListerComptesOdbcGestionnaire liste = new ListerComptesOdbcGestionnaire(comptes, POINT_ACCES);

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
    }
}
