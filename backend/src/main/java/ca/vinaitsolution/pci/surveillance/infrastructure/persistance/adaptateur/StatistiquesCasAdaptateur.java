package ca.vinaitsolution.pci.surveillance.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.surveillance.application.port.StatistiquesCas;
import ca.vinaitsolution.pci.surveillance.application.vue.CasListeVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CasResultatVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CompteInstallationVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CompteJourVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CompteSejourJourVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CompteSejourVue;
import ca.vinaitsolution.pci.surveillance.application.vue.FiltreStatistiquesVue;
import ca.vinaitsolution.pci.surveillance.domaine.port.ParametresSurveillanceRepository;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ReglesWorkflow;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.depot.StatistiquesCasDepot;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Agrégats des cas en base (ST-08, ADR de ST-08 ; ST-70 d) : HQL portable filtré par tenant, portée et période ; la RLS ou la politique
 * de sécurité reste le second rideau. Les identifiants à départager sont triés par leur forme textuelle, qui suit l'ordre de
 * PostgreSQL : l'ordre rendu est le même sur chaque moteur.
 */
@Repository
public class StatistiquesCasAdaptateur implements StatistiquesCas {

    private static final Comparator<Optional<UUID>> SANS_SEJOUR_D_ABORD =
            Comparator.comparing((Optional<UUID> sejour) -> sejour.isPresent()).thenComparing(sejour -> sejour.map(UUID::toString).orElse(""));
    private static final Comparator<CasListeVue> ORDRE_LISTE =
            Comparator.comparing(CasListeVue::debut).thenComparing(ligne -> ligne.casId().toString());

    private final StatistiquesCasDepot depot;
    private final PorteeLocataire portee;
    private final ParametresSurveillanceRepository parametres;

    public StatistiquesCasAdaptateur(StatistiquesCasDepot depot, PorteeLocataire portee, ParametresSurveillanceRepository parametres) {
        this.depot = depot;
        this.portee = portee;
        this.parametres = parametres;
    }

    @Override
    @Transactional(readOnly = true)
    public long compter(LocataireId locataire, FiltreStatistiquesVue filtre, Set<UUID> etats) {
        portee.appliquer(locataire);
        return depot.compter(selection(locataire, filtre, etats));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompteSejourVue> parSejour(LocataireId locataire, FiltreStatistiquesVue filtre, Set<UUID> etats) {
        portee.appliquer(locataire);
        return depot.lignes(StatistiquesCasDepot.PAR_SEJOUR, StatistiquesCasDepot.GROUPER_SEJOUR, selection(locataire, filtre, etats))
                .getResultList().stream().map(ligne -> new CompteSejourVue(Optional.ofNullable((UUID) ligne[0]), (Long) ligne[1]))
                .sorted(Comparator.comparing(CompteSejourVue::sejourId, SANS_SEJOUR_D_ABORD)).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompteSejourJourVue> parSejourEtJour(LocataireId locataire, FiltreStatistiquesVue filtre, Set<UUID> etats) {
        portee.appliquer(locataire);
        return depot.lignes(StatistiquesCasDepot.PAR_SEJOUR_ET_JOUR, StatistiquesCasDepot.GROUPER_SEJOUR_ET_JOUR,
                        selection(locataire, filtre, etats)).getResultList().stream()
                .map(ligne -> new CompteSejourJourVue(Optional.ofNullable((UUID) ligne[0]), (LocalDate) ligne[1], (Long) ligne[2])).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompteJourVue> parJour(LocataireId locataire, FiltreStatistiquesVue filtre) {
        portee.appliquer(locataire);
        return depot.lignes(StatistiquesCasDepot.PAR_JOUR, StatistiquesCasDepot.GROUPER_JOUR, tous(locataire, filtre)).getResultList()
                .stream().map(ligne -> new CompteJourVue((LocalDate) ligne[0], (Long) ligne[1])).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompteInstallationVue> parInstallation(LocataireId locataire, FiltreStatistiquesVue filtre) {
        portee.appliquer(locataire);
        return depot.lignes(StatistiquesCasDepot.PAR_INSTALLATION, StatistiquesCasDepot.GROUPER_INSTALLATION, tous(locataire, filtre))
                .getResultList().stream().map(ligne -> new CompteInstallationVue((UUID) ligne[0], (Long) ligne[1]))
                .sorted(Comparator.comparingLong(CompteInstallationVue::cas).reversed()
                        .thenComparing(compte -> compte.installationId().toString())).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CasListeVue> casRetenus(LocataireId locataire, FiltreStatistiquesVue filtre, Set<UUID> etats, int borne) {
        portee.appliquer(locataire);
        return liste(selection(locataire, filtre, etats), borne);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CasResultatVue> resultatsDeclencheurs(LocataireId locataire, FiltreStatistiquesVue filtre, Set<UUID> etats, int borne) {
        portee.appliquer(locataire);
        return depot.lignes(StatistiquesCasDepot.RESULTATS, StatistiquesCasDepot.ORDONNER_LISTE, selection(locataire, filtre, etats))
                .setMaxResults(borne).getResultList().stream()
                .map(ligne -> new CasResultatVue((UUID) ligne[0], Optional.ofNullable((UUID) ligne[1]))).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CasListeVue> liste(LocataireId locataire, FiltreStatistiquesVue filtre, int borne) {
        portee.appliquer(locataire);
        return liste(tous(locataire, filtre), borne);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<String> catalogueProgrammes(LocataireId locataire) {
        return parametres.charger(locataire).programmes().map(catalogue -> catalogue.valeur().toString());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<String> catalogueEtats(LocataireId locataire) {
        return parametres.charger(locataire).workflow().etats().map(CatalogueRef::valeur).map(UUID::toString);
    }

    private List<CasListeVue> liste(StatistiquesCasDepot.Selection selection, int borne) {
        return depot.lignes(StatistiquesCasDepot.LISTE, StatistiquesCasDepot.ORDONNER_LISTE, selection).setMaxResults(borne)
                .getResultList().stream().map(ligne -> new CasListeVue((UUID) ligne[0], (UUID) ligne[1], Optional.ofNullable((UUID) ligne[2]),
                        (LocalDate) ligne[3], Optional.ofNullable((UUID) ligne[4]))).sorted(ORDRE_LISTE).toList();
    }

    private static StatistiquesCasDepot.Selection tous(LocataireId locataire, FiltreStatistiquesVue filtre) {
        return new StatistiquesCasDepot.Selection(locataire.valeur(), filtre, Set.of(), false);
    }

    /** Les cas sans décision sont à l'état initial du workflow : retenus seulement si cet état l'est. */
    private StatistiquesCasDepot.Selection selection(LocataireId locataire, FiltreStatistiquesVue filtre, Set<UUID> etats) {
        if (etats.isEmpty()) {
            return tous(locataire, filtre);
        }
        boolean sansDecision = parametres.charger(locataire).workflow().regles().map(ReglesWorkflow::etatInitial).map(ValeurRef::valeur)
                .filter(etats::contains).isPresent();
        return new StatistiquesCasDepot.Selection(locataire.valeur(), filtre, etats, sansDecision);
    }
}
