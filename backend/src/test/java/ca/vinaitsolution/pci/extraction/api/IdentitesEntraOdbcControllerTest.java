package ca.vinaitsolution.pci.extraction.api;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.extraction.api.controller.IdentitesEntraOdbcController;
import ca.vinaitsolution.pci.extraction.api.dto.CompteOdbcRattacheReponse;
import ca.vinaitsolution.pci.extraction.api.dto.IdentiteEntraDemande;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.RattacherIdentiteEntraGestionnaire;
import ca.vinaitsolution.pci.extraction.application.vue.CompteOdbcVue;
import ca.vinaitsolution.pci.extraction.doublure.ComptesOdbcMemoire;
import ca.vinaitsolution.pci.extraction.domaine.valeur.ModeCompteOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.ModesComptesOdbc;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

/**
 * ST-77, CA-1 : sur une installation qui offre ENTRA, le rattachement réussi répond 201 avec le nom de l'identité, sans aucun secret,
 * et le compte est enregistré au tenant de la requête par son auteur. Aucune base de test ne résout une identité Entra ID : le chemin
 * réussi se vérifie ici contre la doublure du port, les refus contre l'API complète ({@code ComptesOdbcControllerTest}).
 */
class IdentitesEntraOdbcControllerTest {

    private static final LocataireId LOCATAIRE = new LocataireId(UUID.randomUUID());

    private final ComptesOdbcMemoire comptes = new ComptesOdbcMemoire();
    private final IdentitesEntraOdbcController controleur = new IdentitesEntraOdbcController(() -> LOCATAIRE,
            () -> new Acteur("pilote-1"),
            new RattacherIdentiteEntraGestionnaire(comptes, comptes, new ModesComptesOdbc(Set.of(ModeCompteOdbc.ENTRA))));

    @Test
    void doitRepondreCreeAvecLeNomDeLIdentiteRattachee() {
        // Arrange
        IdentiteEntraDemande demande = new IdentiteEntraDemande(" analyste@organisme.example ", "Excel de la PCI");

        // Act
        ResponseEntity<CompteOdbcRattacheReponse> reponse = controleur.rattacher(demande);

        // Assert
        assertThat(reponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(reponse.getBody()).isEqualTo(new CompteOdbcRattacheReponse("analyste@organisme.example"));
        assertThat(comptes.actifs(LOCATAIRE)).extracting(CompteOdbcVue::nom, CompteOdbcVue::creePar, CompteOdbcVue::mode)
                .containsExactly(tuple("analyste@organisme.example", "pilote-1", ModeCompteOdbc.ENTRA));
    }
}
