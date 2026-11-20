package ca.vinaitsolution.pci.integration.infrastructure.config;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.ModulesInactifs;
import ca.vinaitsolution.pci.commun.application.port.RegistreLocataires;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.ReceptionTransportGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.RecevoirMessageGestionnaire;
import ca.vinaitsolution.pci.integration.application.requete.gestionnaire.ListerEcouteursGestionnaire;
import ca.vinaitsolution.pci.integration.infrastructure.mllp.DependancesMllp;
import ca.vinaitsolution.pci.integration.infrastructure.mllp.adaptateur.EcouteurMllpAdaptateur;
import ca.vinaitsolution.pci.integration.infrastructure.proprietes.ProprietesMllp;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Réception HL7 par MLLP (ST-15, ADR 0030) : réception par transport sans jeton, écouteurs déclarés par l'exploitant, leur état. */
@Configuration
public class ConfigurationMllp {

    @Bean
    ReceptionTransportGestionnaire receptionTransportGestionnaire(RecevoirMessageGestionnaire reception,
                                                                  ReceptionTransportGestionnaire.Controles controles,
                                                                  ReceptionTransportGestionnaire.Outils outils) {
        return new ReceptionTransportGestionnaire(reception, controles, outils);
    }

    @Bean
    ReceptionTransportGestionnaire.Controles controlesReceptionTransport(RegistreLocataires registre, ModulesInactifs modules) {
        return new ReceptionTransportGestionnaire.Controles(registre, modules);
    }

    @Bean
    ReceptionTransportGestionnaire.Outils outilsReceptionTransport(Horloge horloge, GenerateurIdentifiant generateur) {
        return new ReceptionTransportGestionnaire.Outils(horloge, generateur);
    }

    @Bean
    EcouteurMllpAdaptateur ecouteurMllpAdaptateur(ProprietesMllp proprietes, ReceptionTransportGestionnaire reception, MeterRegistry mesures,
                                                  DependancesMllp.Outils outils) {
        return new EcouteurMllpAdaptateur(proprietes, new DependancesMllp(reception, mesures, outils.generateur(), outils.horloge()));
    }

    @Bean
    DependancesMllp.Outils outilsMllp(Horloge horloge, GenerateurIdentifiant generateur) {
        return new DependancesMllp.Outils(horloge, generateur);
    }

    @Bean
    ListerEcouteursGestionnaire listerEcouteursGestionnaire(EcouteurMllpAdaptateur etat) {
        return new ListerEcouteursGestionnaire(etat);
    }
}
