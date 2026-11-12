package ca.vinaitsolution.pci.retention.infrastructure.config;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.retention.application.commande.gestionnaire.DefinirDureesGestionnaire;
import ca.vinaitsolution.pci.retention.application.commande.gestionnaire.PurgerGestionnaire;
import ca.vinaitsolution.pci.retention.application.port.Destruction;
import ca.vinaitsolution.pci.retention.application.port.PurgeLecture;
import ca.vinaitsolution.pci.retention.application.requete.gestionnaire.LireDureesGestionnaire;
import ca.vinaitsolution.pci.retention.application.requete.gestionnaire.ListerPurgesGestionnaire;
import ca.vinaitsolution.pci.retention.domaine.port.DureesRetentionRepository;
import ca.vinaitsolution.pci.retention.domaine.port.RegistrePurgesRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfigurationRetention {

    @Bean
    DefinirDureesGestionnaire definirPolitiqueGestionnaire(DureesRetentionRepository politiques) {
        return new DefinirDureesGestionnaire(politiques);
    }

    @Bean
    PurgerGestionnaire.Services servicesPurge(Horloge horloge, GenerateurIdentifiant generateur) {
        return new PurgerGestionnaire.Services(horloge, generateur);
    }

    @Bean
    PurgerGestionnaire purgerGestionnaire(DureesRetentionRepository politiques, Destruction destruction, RegistrePurgesRepository registre,
                                          PurgerGestionnaire.Services services) {
        return new PurgerGestionnaire(politiques, destruction, registre, services);
    }

    @Bean
    LireDureesGestionnaire lirePolitiqueGestionnaire(DureesRetentionRepository politiques) {
        return new LireDureesGestionnaire(politiques);
    }

    @Bean
    ListerPurgesGestionnaire listerPurgesGestionnaire(PurgeLecture lecture) {
        return new ListerPurgesGestionnaire(lecture);
    }
}
