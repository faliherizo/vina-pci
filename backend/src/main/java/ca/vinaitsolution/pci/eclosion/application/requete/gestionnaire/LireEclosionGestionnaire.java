package ca.vinaitsolution.pci.eclosion.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.eclosion.application.requete.LireEclosionRequete;
import ca.vinaitsolution.pci.eclosion.application.vue.EclosionDetailVue;
import ca.vinaitsolution.pci.eclosion.application.vue.EclosionVue;
import ca.vinaitsolution.pci.eclosion.domaine.entite.Eclosion;
import ca.vinaitsolution.pci.eclosion.domaine.port.EclosionRepository;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.CasRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.Cloture;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.CourbeEpidemique;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.EclosionId;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.PermissionEclosion;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.Rattachement;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.Signature;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.SystemeSource;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.surveillance.application.port.ObservationCas;
import ca.vinaitsolution.pci.surveillance.application.vue.CasObserveVue;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Fiche d'une éclosion visible (ST-06, CA-4) : cas rattachés relus dans surveillance (au plus {@link Eclosion#MAXIMUM_CAS}),
 * ligne du temps et courbe épidémique par date de début ; système source d'une éclosion reprise (ST-50). Hors portée de lecture :
 * vide (404).
 */
public class LireEclosionGestionnaire {

    private final EclosionRepository eclosions;
    private final ObservationCas observation;
    private final PorteeUtilisateur portee;

    public LireEclosionGestionnaire(EclosionRepository eclosions, ObservationCas observation, PorteeUtilisateur portee) {
        this.eclosions = eclosions;
        this.observation = observation;
        this.portee = portee;
    }

    public Optional<EclosionDetailVue> traiter(LireEclosionRequete requete) {
        return eclosions.charger(requete.locataire(), new EclosionId(requete.eclosion()))
                .filter(eclosion -> eclosion.perimetre().lieux().stream().anyMatch(lieu -> portee.autorise(
                        PermissionEclosion.LIRE.code(), lieu.valeur().toString())))
                .map(eclosion -> detail(requete, eclosion));
    }

    private EclosionDetailVue detail(LireEclosionRequete requete, Eclosion eclosion) {
        Map<UUID, CasObserveVue> observes = observation.observes(requete.locataire(), eclosion.cas().stream().map(CasRef::valeur)
                .collect(Collectors.toUnmodifiableSet())).stream().collect(Collectors.toMap(CasObserveVue::id, Function.identity()));
        Eclosion.Suivi suivi = eclosion.suivi();
        List<EclosionDetailVue.CasRattacheVue> cas = suivi.rattachements().stream()
                .map(rattachement -> rattache(rattachement, Optional.ofNullable(observes.get(rattachement.cas().valeur()))))
                .sorted(Comparator.comparing((EclosionDetailVue.CasRattacheVue vue) -> vue.observe()
                        .map(EclosionDetailVue.CasObserveVue::debut).orElse(LocalDate.MAX))
                        .thenComparing(vue -> vue.rattachement().le()))
                .toList();
        List<EclosionDetailVue.PointCourbeVue> courbe = CourbeEpidemique.de(observes.values().stream().map(CasObserveVue::debut)
                .toList()).points().stream().map(point -> new EclosionDetailVue.PointCourbeVue(point.jour(), point.nombre())).toList();
        return new EclosionDetailVue(resume(eclosion), signature(eclosion.ouverture().signature()),
                eclosion.perimetre().mesures().stream().map(ValeurRef::valeur).sorted().toList(),
                new EclosionDetailVue.Suivi(cas, suivi.cloture().map(Cloture::signature).map(LireEclosionGestionnaire::signature),
                        courbe, suivi.version()), eclosion.ouverture().reprisDe().map(SystemeSource::valeur));
    }

    private static EclosionVue resume(Eclosion eclosion) {
        Eclosion.Ouverture ouverture = eclosion.ouverture();
        return new EclosionVue(eclosion.id().valeur(), ouverture.numero().valeur(),
                new EclosionVue.Classement(ouverture.categorie().valeur(), ouverture.agent().map(ValeurRef::valeur)),
                new EclosionVue.Periode(ouverture.debut(), eclosion.suivi().cloture().map(Cloture::fin)),
                eclosion.perimetre().lieux().stream().map(InstallationRef::valeur).sorted().toList(), eclosion.cas().size());
    }

    private static EclosionDetailVue.CasRattacheVue rattache(Rattachement rattachement, Optional<CasObserveVue> observe) {
        return new EclosionDetailVue.CasRattacheVue(rattachement.cas().valeur(), observe.map(cas ->
                new EclosionDetailVue.CasObserveVue(cas.patientId(), cas.programmeId(), cas.installationId(), cas.debut())),
                rattachement.justification(), signature(rattachement.signature()));
    }

    private static EclosionDetailVue.Signature signature(Signature signature) {
        return new EclosionDetailVue.Signature(signature.auteur().sujet(), signature.le());
    }
}
