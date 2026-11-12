package ca.vinaitsolution.pci.eclosion.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.eclosion.application.requete.ListerSignauxRequete;
import ca.vinaitsolution.pci.eclosion.application.vue.SignalVue;
import ca.vinaitsolution.pci.eclosion.domaine.port.EclosionRepository;
import ca.vinaitsolution.pci.eclosion.domaine.port.ParametresEclosionRepository;
import ca.vinaitsolution.pci.eclosion.domaine.service.DetecteurRegroupements;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.CasObserve;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.CasRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.PermissionEclosion;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.RegleSignal;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.ReglesSignal;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.surveillance.application.port.ObservationCas;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Signaux de regroupement des installations visibles (ST-06, CA-1) : calculés à la lecture, jamais transformés en éclosion
 * (règle 2). Au plus {@link ReferentielBorne#MAXIMUM} signaux (≤ 50 règles × installations visibles).
 */
public class ListerSignauxGestionnaire {

    private final ParametresEclosionRepository parametres;
    private final EclosionRepository eclosions;
    private final ObservationCas observation;
    private final PorteeUtilisateur portee;

    public ListerSignauxGestionnaire(ParametresEclosionRepository parametres, EclosionRepository eclosions,
                                     ObservationCas observation, PorteeUtilisateur portee) {
        this.parametres = parametres;
        this.eclosions = eclosions;
        this.observation = observation;
        this.portee = portee;
    }

    @ReferentielBorne
    public List<SignalVue> traiter(ListerSignauxRequete requete) {
        LocataireId locataire = requete.locataire();
        ReglesSignal regles = parametres.charger(locataire).regles();
        if (regles.regles().isEmpty()) {
            return List.of();
        }
        LocalDate aujourdhui = requete.aujourdhui();
        int fenetre = regles.regles().stream().mapToInt(RegleSignal::fenetreJours).max().orElseThrow();
        List<CasObserve> cas = observation.recents(locataire, regles.regles().stream().map(regle -> regle.programme().valeur())
                .collect(Collectors.toUnmodifiableSet()), aujourdhui.minusDays(fenetre - 1L)).stream()
                .map(vue -> new CasObserve(new CasRef(vue.id()), new ValeurRef(vue.programmeId()),
                        vue.installationId().map(InstallationRef::new), vue.debut())).toList();
        Set<CasRef> rattaches = eclosions.rattaches(locataire, cas.stream().map(CasObserve::cas).collect(Collectors.toUnmodifiableSet()));
        return DetecteurRegroupements.detecter(regles, cas, rattaches, aujourdhui).stream()
                .filter(signal -> portee.autorise(PermissionEclosion.LIRE.code(), signal.installation().valeur().toString()))
                .limit(ReferentielBorne.MAXIMUM)
                .map(signal -> new SignalVue(signal.regle().programme().valeur(), new SignalVue.Regle(signal.regle().seuil(),
                        signal.regle().fenetreJours()), signal.installation().valeur(), signal.cas().stream().map(CasRef::valeur).toList()))
                .toList();
    }
}
