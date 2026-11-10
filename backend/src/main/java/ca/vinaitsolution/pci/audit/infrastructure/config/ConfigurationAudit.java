package ca.vinaitsolution.pci.audit.infrastructure.config;

import ca.vinaitsolution.pci.audit.application.commande.gestionnaire.ConsignerConsultationGestionnaire;
import ca.vinaitsolution.pci.audit.domaine.port.ConsultationSensibleRepository;
import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfigurationAudit {

    @Bean
    ConsignerConsultationGestionnaire consignerConsultationGestionnaire(ConsultationSensibleRepository journal,
                                                                        GenerateurIdentifiant generateur,
                                                                        Horloge horloge) {
        return new ConsignerConsultationGestionnaire(journal, generateur, horloge);
    }
}
