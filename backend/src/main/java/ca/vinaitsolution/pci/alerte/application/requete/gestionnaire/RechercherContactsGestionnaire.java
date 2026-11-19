package ca.vinaitsolution.pci.alerte.application.requete.gestionnaire;

import ca.vinaitsolution.pci.alerte.application.requete.RechercherContactsRequete;
import ca.vinaitsolution.pci.alerte.application.vue.ContactVue;
import ca.vinaitsolution.pci.alerte.domaine.port.PortageRepository;
import ca.vinaitsolution.pci.alerte.domaine.service.RegroupementContacts;
import ca.vinaitsolution.pci.alerte.domaine.valeur.Contact;
import ca.vinaitsolution.pci.alerte.domaine.valeur.Exposition;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.validator.ErreursValidation;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.port.CoPresences;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

/**
 * Contacts d'un patient index (ST-17, règles 1 et 2) : co-présences par unité sur la période (au plus 90 jours), regroupées par
 * patient ; un contact déjà porteur ou suivi aujourd'hui est signalé.
 */
public class RechercherContactsGestionnaire {

    static final String PERIODE_INVALIDE = "alerte.contacts.periode-invalide";
    static final String DUREE_INVALIDE = "alerte.contacts.duree-invalide";
    static final Duration PERIODE_MAXIMALE = Duration.ofDays(90);

    private final CoPresences presences;
    private final PortageRepository portages;
    private final Horloge horloge;

    public RechercherContactsGestionnaire(CoPresences presences, PortageRepository portages, Horloge horloge) {
        this.presences = presences;
        this.portages = portages;
        this.horloge = horloge;
    }

    @ReferentielBorne
    public List<ContactVue> traiter(RechercherContactsRequete requete) {
        valider(requete);
        List<Exposition> expositions = presences.coPresences(requete.locataire(), requete.patient().toString(),
                new CoPresences.Periode(requete.debut(), requete.fin())).stream()
                .map(presence -> new Exposition(new PatientRef(presence.patientId()), presence.installationId(), presence.uniteId(),
                        presence.debut(), presence.fin()))
                .toList();
        LocalDate aujourdhui = horloge.aujourdhui();
        return RegroupementContacts.regrouper(expositions, requete.minutesMinimales() == null ? 0 : requete.minutesMinimales()).stream()
                .map(contact -> vue(requete.locataire(), contact, aujourdhui)).toList();
    }

    private ContactVue vue(LocataireId locataire, Contact contact, LocalDate aujourdhui) {
        return new ContactVue(contact.patient().valeur(), contact.minutes(), !portages.actifsLe(locataire, contact.patient(), aujourdhui).isEmpty(),
                contact.expositions().stream().map(exposition -> new ContactVue.ExpositionVue(exposition.installation(), exposition.unite(), exposition.debut(),
                        exposition.fin(), exposition.minutes())).toList());
    }

    private static void valider(RechercherContactsRequete requete) {
        ErreursValidation erreurs = new ErreursValidation();
        if (requete.debut() == null || requete.fin() == null || !requete.fin().isAfter(requete.debut())
                || Duration.between(requete.debut(), requete.fin()).compareTo(PERIODE_MAXIMALE) > 0) {
            erreurs.ajouter("periode", PERIODE_INVALIDE);
        }
        if (requete.minutesMinimales() != null && requete.minutesMinimales() < 0) {
            erreurs.ajouter("minutesMinimales", DUREE_INVALIDE);
        }
        erreurs.verifier();
    }
}
