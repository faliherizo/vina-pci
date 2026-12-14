package ca.vinaitsolution.pci.parcours.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.parcours.application.port.VentilationSejours;
import ca.vinaitsolution.pci.parcours.application.requete.gestionnaire.TraductionCliniqueGestionnaire;
import ca.vinaitsolution.pci.parcours.application.vue.AxeSejourVue;
import ca.vinaitsolution.pci.parcours.application.vue.CliniqueVue;
import ca.vinaitsolution.pci.parcours.application.vue.PeriodePresenceVue;
import ca.vinaitsolution.pci.parcours.application.vue.PresenceAxeVue;
import ca.vinaitsolution.pci.parcours.application.vue.ValeurAxeVue;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.depot.PatientsJoursDepot;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

/** Ventilation des séjours en base (ST-16 b) : agrégats HQL filtrés par tenant ; la RLS reste le second rideau. */
@Repository
public class VentilationSejoursAdaptateur implements VentilationSejours {

    private final PatientsJoursDepot depot;
    private final PorteeLocataire portee;
    private final TraductionCliniqueGestionnaire traduction;

    public VentilationSejoursAdaptateur(PatientsJoursDepot depot, PorteeLocataire portee, TraductionCliniqueGestionnaire traduction) {
        this.depot = depot;
        this.portee = portee;
        this.traduction = traduction;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<UUID, ValeurAxeVue> valeurs(LocataireId locataire, AxeSejourVue axe, Set<UUID> sejours) {
        if (sejours.isEmpty()) {
            return Map.of();
        }
        portee.appliquer(locataire);
        UnaryOperator<ValeurAxeVue> traducteur = traducteur(locataire, axe);
        return depot.valeurs(locataire.valeur(), axe, sejours).stream()
                .collect(Collectors.toMap(PatientsJoursDepot.ValeurSejour::sejour, ligne -> traducteur.apply(valeur(ligne.valeur()))));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PresenceAxeVue> patientsJours(LocataireId locataire, AxeSejourVue axe, PeriodePresenceVue periode) {
        portee.appliquer(locataire);
        UnaryOperator<ValeurAxeVue> traducteur = traducteur(locataire, axe);
        PatientsJoursDepot.Fenetre fenetre = new PatientsJoursDepot.Fenetre(periode.installationId(), periode.debut(),
                periode.fin().plusDays(1));
        return depot.parAxe(locataire.valeur(), axe, fenetre).stream()
                .map(ligne -> new PresenceAxeVue(traducteur.apply(valeur(ligne.valeur())), ligne.jours())).toList();
    }

    private UnaryOperator<ValeurAxeVue> traducteur(LocataireId locataire, AxeSejourVue axe) {
        if (!AxeSejourVue.SPECIALITE.equals(axe)) {
            return UnaryOperator.identity();
        }
        UnaryOperator<CliniqueVue.CodeVue> specialites = traduction.specialites(locataire);
        return valeur -> {
            String systeme = valeur.cle().substring(0, valeur.cle().indexOf('|'));
            CliniqueVue.CodeVue traduite = specialites.apply(new CliniqueVue.CodeVue(systeme, valeur.code(), Map.of()));
            return new ValeurAxeVue(valeur.cle(), valeur.code(), valeur.nom(), traduite.libelles());
        };
    }

    private static ValeurAxeVue valeur(PatientsJoursDepot.ValeurAxe ligne) {
        return new ValeurAxeVue(ligne.systeme() + "|" + ligne.code(), ligne.code(), Optional.ofNullable(ligne.nom()), Map.of());
    }
}
