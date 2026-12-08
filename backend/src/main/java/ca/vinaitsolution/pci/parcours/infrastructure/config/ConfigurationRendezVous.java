package ca.vinaitsolution.pci.parcours.infrastructure.config;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.commun.application.port.PublicateurEvenements;
import ca.vinaitsolution.pci.parcours.application.commande.gestionnaire.RecevoirRendezVousGestionnaire;
import ca.vinaitsolution.pci.parcours.application.port.RendezVousLecture;
import ca.vinaitsolution.pci.parcours.application.requete.gestionnaire.ListerRendezVousAttendusGestionnaire;
import ca.vinaitsolution.pci.parcours.domaine.port.RendezVousRepository;
import ca.vinaitsolution.pci.patient.application.port.EquivalencesPatients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Rendez-vous reçus d'eRDV et porteurs attendus en clinique (ST-51). */
@Configuration
public class ConfigurationRendezVous {

    @Bean
    RecevoirRendezVousGestionnaire.Signalement signalementRendezVous(Horloge horloge, PublicateurEvenements publicateur) {
        return new RecevoirRendezVousGestionnaire.Signalement(horloge, publicateur);
    }

    @Bean
    RecevoirRendezVousGestionnaire recevoirRendezVousGestionnaire(RendezVousRepository rendezVous, EquivalencesPatients equivalences,
                                                                  GenerateurIdentifiant generateur,
                                                                  RecevoirRendezVousGestionnaire.Signalement signalement) {
        return new RecevoirRendezVousGestionnaire(rendezVous, equivalences, generateur, signalement);
    }

    @Bean
    ListerRendezVousAttendusGestionnaire listerRendezVousAttendusGestionnaire(RendezVousLecture lecture, PorteeUtilisateur portee,
                                                                              Horloge horloge) {
        return new ListerRendezVousAttendusGestionnaire(lecture, portee, horloge);
    }
}
