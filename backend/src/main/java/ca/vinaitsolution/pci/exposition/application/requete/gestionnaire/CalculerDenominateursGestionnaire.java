package ca.vinaitsolution.pci.exposition.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.port.ExpositionLecture;
import ca.vinaitsolution.pci.exposition.application.requete.CalculerDenominateursRequete;
import ca.vinaitsolution.pci.exposition.application.vue.CumulVue;
import ca.vinaitsolution.pci.exposition.application.vue.DenominateursVue;
import ca.vinaitsolution.pci.exposition.domaine.port.ParametresExpositionRepository;
import ca.vinaitsolution.pci.exposition.domaine.service.CalculDenominateurs;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Cumul;
import ca.vinaitsolution.pci.exposition.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PermissionExposition;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Periode;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.parcours.application.port.PresenceSejours;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Dénominateurs d'une installation sur une période (ST-03 bis, règle 4, CA-3) : patients-jours de parcours, jours-exposition ou
 * nombre d'expositions par type selon le mode du tenant. Installation hors portée de lecture : vide (404, CA-5) ; une
 * installation inconnue du tenant n'a ni séjour ni exposition (dénominateurs nuls).
 */
public class CalculerDenominateursGestionnaire {

    static final String DEBUT_REQUIS = "exposition.periode.debut-requis";
    static final String FIN_REQUISE = "exposition.periode.fin-requise";
    static final String PERIODE_INVALIDE = "exposition.periode.invalide";

    private final ParametresExpositionRepository parametres;
    private final ExpositionLecture lecture;
    private final PresenceSejours presence;
    private final PorteeUtilisateur portee;

    public CalculerDenominateursGestionnaire(ParametresExpositionRepository parametres, ExpositionLecture lecture,
                                             PresenceSejours presence, PorteeUtilisateur portee) {
        this.parametres = parametres;
        this.lecture = lecture;
        this.presence = presence;
        this.portee = portee;
    }

    public Optional<DenominateursVue> traiter(CalculerDenominateursRequete requete) {
        Periode periode = periode(requete);
        LocataireId locataire = requete.locataire();
        String installation = requete.installation().toString();
        if (!portee.autorise(PermissionExposition.LIRE.code(), installation)) {
            return Optional.empty();
        }
        List<Cumul> cumuls = lecture.cumuls(locataire, new InstallationRef(requete.installation()), periode).stream()
                .map(CalculerDenominateursGestionnaire::cumul).toList();
        return Optional.of(new DenominateursVue(requete.installation(), periode.debut(), periode.fin(),
                presence.patientsJours(locataire, installation, periode.debut(), periode.fin()),
                CalculDenominateurs.calculer(parametres.charger(locataire).denombrements(), cumuls).stream()
                        .map(valeur -> new DenominateursVue.Valeur(valeur.type().valeur(), valeur.mode().name(), valeur.valeur())).toList()));
    }

    private static Periode periode(CalculerDenominateursRequete requete) {
        List<ErreurChamp> erreurs = new ArrayList<>();
        requete.debut().ifPresentOrElse(debut -> { }, () -> erreurs.add(new ErreurChamp("debut", DEBUT_REQUIS)));
        requete.fin().ifPresentOrElse(fin -> { }, () -> erreurs.add(new ErreurChamp("fin", FIN_REQUISE)));
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
        if (!Periode.estValide(requete.debut().get(), requete.fin().get())) {
            throw ValidationEchouee.surLeChamp("fin", PERIODE_INVALIDE);
        }
        return new Periode(requete.debut().get(), requete.fin().get());
    }

    private static Cumul cumul(CumulVue vue) {
        return new Cumul(new ValeurRef(vue.typeId()), vue.jours(), vue.debuts());
    }
}
