package ca.vinaitsolution.pci.notification.infrastructure.config;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.ResolutionPermissions;
import ca.vinaitsolution.pci.notification.application.commande.gestionnaire.DefinirParametresNotificationGestionnaire;
import ca.vinaitsolution.pci.notification.application.commande.gestionnaire.EmettreAvisGestionnaire;
import ca.vinaitsolution.pci.notification.application.commande.gestionnaire.MarquerAvisLuGestionnaire;
import ca.vinaitsolution.pci.notification.application.commande.gestionnaire.PreparerNotificationsGestionnaire;
import ca.vinaitsolution.pci.notification.application.commande.gestionnaire.SignalerEvenementGestionnaire;
import ca.vinaitsolution.pci.notification.application.commande.gestionnaire.ToutMarquerLuGestionnaire;
import ca.vinaitsolution.pci.notification.application.port.AvisLecture;
import ca.vinaitsolution.pci.notification.application.requete.gestionnaire.LireParametresNotificationGestionnaire;
import ca.vinaitsolution.pci.notification.application.requete.gestionnaire.ListerAvisGestionnaire;
import ca.vinaitsolution.pci.notification.domaine.port.AvisRepository;
import ca.vinaitsolution.pci.notification.domaine.port.LecturesAvisRepository;
import ca.vinaitsolution.pci.notification.domaine.port.ParametresNotificationRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Avis dans l'application et paramètres des notifications du tenant (ST-32). */
@Configuration
public class ConfigurationAvisNotification {

    @Bean
    EmettreAvisGestionnaire emettreAvisGestionnaire(AvisRepository avis, GenerateurIdentifiant generateur, Horloge horloge) {
        return new EmettreAvisGestionnaire(avis, generateur, horloge);
    }

    @Bean
    SignalerEvenementGestionnaire signalerEvenementGestionnaire(EmettreAvisGestionnaire avis, PreparerNotificationsGestionnaire courriels,
                                                                ParametresNotificationRepository parametres) {
        return new SignalerEvenementGestionnaire(avis, courriels, parametres);
    }

    @Bean
    MarquerAvisLuGestionnaire marquerAvisLuGestionnaire(AvisRepository avis, LecturesAvisRepository lectures,
                                                        ResolutionPermissions permissions, Horloge horloge) {
        return new MarquerAvisLuGestionnaire(avis, lectures, permissions, horloge);
    }

    @Bean
    ToutMarquerLuGestionnaire toutMarquerLuGestionnaire(LecturesAvisRepository lectures, Horloge horloge) {
        return new ToutMarquerLuGestionnaire(lectures, horloge);
    }

    @Bean
    ListerAvisGestionnaire listerAvisGestionnaire(AvisLecture lecture, ResolutionPermissions permissions) {
        return new ListerAvisGestionnaire(lecture, permissions);
    }

    @Bean
    DefinirParametresNotificationGestionnaire definirParametresNotificationGestionnaire(ParametresNotificationRepository parametres) {
        return new DefinirParametresNotificationGestionnaire(parametres);
    }

    @Bean
    LireParametresNotificationGestionnaire lireParametresNotificationGestionnaire(ParametresNotificationRepository parametres) {
        return new LireParametresNotificationGestionnaire(parametres);
    }
}
