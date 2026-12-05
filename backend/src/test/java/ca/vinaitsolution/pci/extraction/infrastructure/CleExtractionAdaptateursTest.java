package ca.vinaitsolution.pci.extraction.infrastructure;

import ca.vinaitsolution.pci.extraction.application.port.ClesExtractionLecture;
import ca.vinaitsolution.pci.extraction.doublure.CleExtractionContrat;
import ca.vinaitsolution.pci.extraction.domaine.port.CleExtractionRepository;
import ca.vinaitsolution.pci.extraction.domaine.valeur.EmpreinteSecret;
import ca.vinaitsolution.pci.extraction.domaine.valeur.SecretCle;
import ca.vinaitsolution.pci.extraction.infrastructure.secret.adaptateur.GenerateurSecretAdaptateur;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Contrat des clés d'extraction contre Spring Data JPA / Hibernate et PostgreSQL réel, sous RLS ; aléa des secrets. */
class CleExtractionAdaptateursTest extends IntegrationPostgres implements CleExtractionContrat {

    @Autowired
    private CleExtractionRepository depot;

    @Autowired
    private ClesExtractionLecture lecture;

    @Override
    public CleExtractionRepository depot() {
        return depot;
    }

    @Override
    public ClesExtractionLecture lecture() {
        return lecture;
    }

    @Test
    void doitTirerDesSecretsDistinctsDe256Bits() {
        // Arrange
        GenerateurSecretAdaptateur generateur = new GenerateurSecretAdaptateur(GenerateurSecretAdaptateur.SHA_256);

        // Act
        SecretCle secret = generateur.nouveau();

        // Assert
        assertThat(secret.valeur()).hasSize(43).matches("[A-Za-z0-9_-]+").isNotEqualTo(generateur.nouveau().valeur());
    }

    @Test
    void doitCalculerLEmpreinteSha256() {
        // Arrange
        GenerateurSecretAdaptateur generateur = new GenerateurSecretAdaptateur(GenerateurSecretAdaptateur.SHA_256);

        // Act
        EmpreinteSecret empreinte = generateur.empreinte(new SecretCle("abc"));

        // Assert
        assertThat(empreinte.valeur()).isEqualTo("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad");
    }

    @Test
    void doitSignalerUnAlgorithmeIndisponible() {
        // Arrange
        GenerateurSecretAdaptateur generateur = new GenerateurSecretAdaptateur("SHA-inexistant");

        // Act & Assert
        assertThatThrownBy(() -> generateur.empreinte(new SecretCle("abc"))).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("SHA-inexistant");
    }
}
