package ca.vinaitsolution.pci.extraction.infrastructure.config;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.EmettreCleExtractionGestionnaire;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.RevoquerCleExtractionGestionnaire;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.VerifierCleExtractionGestionnaire;
import ca.vinaitsolution.pci.extraction.application.port.ClesExtractionLecture;
import ca.vinaitsolution.pci.extraction.application.requete.gestionnaire.ListerClesExtractionGestionnaire;
import ca.vinaitsolution.pci.extraction.domaine.port.CleExtractionRepository;
import ca.vinaitsolution.pci.extraction.infrastructure.secret.adaptateur.GenerateurSecretAdaptateur;
import ca.vinaitsolution.pci.extraction.application.port.GenerateurSecret;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.CreerCompteOdbcGestionnaire;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.RenouvelerCompteOdbcGestionnaire;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.RevoquerCompteOdbcGestionnaire;
import ca.vinaitsolution.pci.extraction.application.port.ComptesOdbc;
import ca.vinaitsolution.pci.extraction.application.port.ComptesOdbcLecture;
import ca.vinaitsolution.pci.extraction.application.port.GenerateurCompteOdbc;
import ca.vinaitsolution.pci.extraction.application.requete.gestionnaire.ListerComptesOdbcGestionnaire;
import ca.vinaitsolution.pci.extraction.infrastructure.odbc.RemiseEnClair;
import ca.vinaitsolution.pci.extraction.infrastructure.odbc.RemiseMotDePasseOdbc;
import ca.vinaitsolution.pci.extraction.infrastructure.odbc.RemiseScram;
import ca.vinaitsolution.pci.extraction.infrastructure.odbc.VerificateurScram;
import ca.vinaitsolution.pci.extraction.infrastructure.odbc.adaptateur.GenerateurCompteOdbcAdaptateur;
import ca.vinaitsolution.pci.extraction.infrastructure.proprietes.ProprietesOdbc;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfigurationExtraction {

    @Bean
    EmettreCleExtractionGestionnaire emettreCleExtractionGestionnaire(CleExtractionRepository cles, GenerateurSecret secrets,
                                                                      GenerateurIdentifiant identifiants, Horloge horloge) {
        return new EmettreCleExtractionGestionnaire(cles, secrets, identifiants, horloge);
    }

    @Bean
    RevoquerCleExtractionGestionnaire revoquerCleExtractionGestionnaire(CleExtractionRepository cles, Horloge horloge) {
        return new RevoquerCleExtractionGestionnaire(cles, horloge);
    }

    @Bean
    VerifierCleExtractionGestionnaire verifierCleExtractionGestionnaire(CleExtractionRepository cles, GenerateurSecret secrets,
                                                                        Horloge horloge) {
        return new VerifierCleExtractionGestionnaire(cles, secrets, horloge);
    }

    @Bean
    GenerateurSecret generateurSecret() {
        return new GenerateurSecretAdaptateur(GenerateurSecretAdaptateur.SHA_256);
    }

    @Bean
    ListerClesExtractionGestionnaire listerClesExtractionGestionnaire(ClesExtractionLecture lecture, Horloge horloge) {
        return new ListerClesExtractionGestionnaire(lecture, horloge);
    }

    @Bean
    @ConditionalOnProperty(name = "pci.sgbd.moteur", havingValue = "postgresql", matchIfMissing = true)
    RemiseMotDePasseOdbc remiseScram() {
        return new RemiseScram(new VerificateurScram(VerificateurScram.PBKDF2));
    }

    @Bean
    @ConditionalOnProperty(name = "pci.sgbd.moteur", havingValue = "sqlserver")
    RemiseMotDePasseOdbc remiseEnClair() {
        return new RemiseEnClair();
    }

    @Bean
    GenerateurCompteOdbc generateurCompteOdbc() {
        return new GenerateurCompteOdbcAdaptateur();
    }

    @Bean
    CreerCompteOdbcGestionnaire creerCompteOdbcGestionnaire(ComptesOdbc comptes, ComptesOdbcLecture lecture, GenerateurCompteOdbc generateur) {
        return new CreerCompteOdbcGestionnaire(comptes, lecture, generateur);
    }

    @Bean
    RenouvelerCompteOdbcGestionnaire renouvelerCompteOdbcGestionnaire(ComptesOdbc comptes, ComptesOdbcLecture lecture,
                                                                      GenerateurCompteOdbc generateur) {
        return new RenouvelerCompteOdbcGestionnaire(comptes, lecture, generateur);
    }

    @Bean
    RevoquerCompteOdbcGestionnaire revoquerCompteOdbcGestionnaire(ComptesOdbc comptes, ComptesOdbcLecture lecture) {
        return new RevoquerCompteOdbcGestionnaire(comptes, lecture);
    }

    @Bean
    ListerComptesOdbcGestionnaire listerComptesOdbcGestionnaire(ComptesOdbcLecture lecture, ProprietesOdbc proprietes) {
        return new ListerComptesOdbcGestionnaire(lecture, proprietes.pointAcces());
    }
}
