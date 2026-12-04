package ca.vinaitsolution.pci.analytique.application.requete.gestionnaire;

import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.PorteeAnalytiqueGestionnaire;
import ca.vinaitsolution.pci.analytique.application.port.StrategieVentilation;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerIndicateurRequete;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerIndicateurVentileRequete;
import ca.vinaitsolution.pci.analytique.application.vue.LigneVentileeVue;
import ca.vinaitsolution.pci.analytique.application.vue.ResultatIndicateurVue;
import ca.vinaitsolution.pci.analytique.application.vue.ResultatVentileVue;
import ca.vinaitsolution.pci.analytique.domaine.exception.InstallationIntrouvable;
import ca.vinaitsolution.pci.analytique.domaine.exception.VentilationImpossible;
import ca.vinaitsolution.pci.analytique.domaine.service.VentilationTaux;
import ca.vinaitsolution.pci.analytique.domaine.valeur.AxeVentilation;
import ca.vinaitsolution.pci.analytique.domaine.valeur.LigneVentilee;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Periode;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Taux;
import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.port.InstallationLecture;
import ca.vinaitsolution.pci.organisation.application.port.TypesInstallation;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;
import ca.vinaitsolution.pci.organisation.application.vue.TypeInstallationVue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Taux ventilé par mission de l'installation (ST-36, C-68, Q-76) : la mission est le type d'installation du catalogue que le tenant a
 * désigné (MT-04). Le taux de chaque installation retenue (l'installation demandée, ou toute la portée de lecture) suit les règles de
 * ST-08 ; une mission cumule les numérateurs et les dénominateurs de ses installations (taux poolé). Les cas d'une installation sans
 * mission sont non attribués, ses dénominateurs restent au taux global.
 */
public class VentilationParMissionGestionnaire implements StrategieVentilation {

    private final CalculerIndicateurGestionnaire calcul;
    private final PorteeAnalytiqueGestionnaire portee;
    private final InstallationLecture installations;
    private final TypesInstallation types;

    public VentilationParMissionGestionnaire(CalculerIndicateurGestionnaire calcul, PorteeAnalytiqueGestionnaire portee,
                                             InstallationLecture installations, TypesInstallation types) {
        this.calcul = calcul;
        this.portee = portee;
        this.installations = installations;
        this.types = types;
    }

    @Override
    public Optional<ResultatVentileVue> ventiler(CalculerIndicateurVentileRequete requete) {
        CalculerIndicateurRequete base = requete.calcul();
        Periode periode = Periode.saisie(base.debut(), base.fin());
        Map<UUID, TypeInstallationVue> missions = types.types(base.locataire()).stream()
                .collect(Collectors.toMap(TypeInstallationVue::id, Function.identity()));
        List<Calculee> calculees = retenues(base.locataire(), base.installation(), periode).stream()
                .flatMap(installation -> calcul.traiter(new CalculerIndicateurRequete(base.locataire(), base.indicateur(),
                        Optional.of(installation.id()), Optional.of(periode.debut()), Optional.of(periode.fin())))
                        .map(resultat -> new Calculee(installation.typeId().map(missions::get), resultat)).stream())
                .toList();
        if (calculees.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(regrouper(base.installation(), periode, calculees));
    }

    /**
     * Installations du tenant dans la portée de lecture (celle demandée seulement, s'il y en a une) ; aucune : 404. Une liste qui atteint
     * la borne du référentiel peut être tronquée : le taux serait partiel sans le dire, il est refusé (422).
     */
    private List<InstallationVue> retenues(LocataireId locataire, Optional<UUID> demandee, Periode periode) {
        Optional<Set<UUID>> perimetre = portee.perimetre(demandee);
        List<InstallationVue> listees = installations.lister(locataire, periode.fin());
        if (listees.size() >= ReferentielBorne.MAXIMUM) {
            throw new VentilationImpossible(VentilationImpossible.TROP_D_INSTALLATIONS);
        }
        List<InstallationVue> retenues = listees.stream()
                .filter(installation -> perimetre.map(lieux -> lieux.contains(installation.id())).orElse(true)).toList();
        if (retenues.isEmpty()) {
            throw new InstallationIntrouvable();
        }
        return retenues;
    }

    private static ResultatVentileVue regrouper(Optional<UUID> demandee, Periode periode, List<Calculee> calculees) {
        ResultatIndicateurVue premier = calculees.getFirst().resultat();
        int multiplicateur = premier.indicateur().formule().multiplicateur();
        long numerateur = calculees.stream().mapToLong(Calculee::numerateur).sum();
        long denominateur = calculees.stream().mapToLong(Calculee::denominateur).sum();
        long nonAttribues = calculees.stream().filter(calculee -> calculee.mission().isEmpty()).mapToLong(Calculee::numerateur).sum();
        ResultatIndicateurVue global = new ResultatIndicateurVue(premier.indicateur(), demandee, periode.debut(), periode.fin(),
                new ResultatIndicateurVue.Calcul(numerateur, denominateur, new Taux(numerateur, denominateur, multiplicateur).valeur()));
        return new ResultatVentileVue(global, AxeVentilation.MISSION.name(), lignes(calculees, multiplicateur), nonAttribues);
    }

    /** Une ligne par mission rencontrée, triée par clé (identifiant du type). */
    private static List<LigneVentileeVue> lignes(List<Calculee> calculees, int multiplicateur) {
        Map<String, Long> numerateurs = new HashMap<>();
        Map<String, Long> denominateurs = new HashMap<>();
        Map<String, TypeInstallationVue> valeurs = new HashMap<>();
        calculees.forEach(calculee -> calculee.mission().ifPresent(mission -> {
            String cle = mission.id().toString();
            numerateurs.merge(cle, calculee.numerateur(), Long::sum);
            denominateurs.merge(cle, calculee.denominateur(), Long::sum);
            valeurs.put(cle, mission);
        }));
        return VentilationTaux.ventiler(numerateurs, denominateurs, multiplicateur).stream()
                .map(ligne -> ligne(valeurs.get(ligne.cle()), ligne)).toList();
    }

    private static LigneVentileeVue ligne(TypeInstallationVue mission, LigneVentilee ligne) {
        return new LigneVentileeVue(new LigneVentileeVue.Valeur(ligne.cle(), mission.code(), Optional.empty(), mission.libelles(),
                Optional.empty()), new ResultatIndicateurVue.Calcul(ligne.taux().numerateur(), ligne.taux().denominateur(),
                ligne.taux().valeur()));
    }

    /**
     * Taux d'une installation retenue et sa mission (vide : sans type, ou type hors du catalogue désigné). Classe plutôt que record : les
     * accesseurs d'un record sont publics, et la règle des lectures paginées vise toute méthode publique d'un gestionnaire de requête.
     */
    private static final class Calculee {

        private final Optional<TypeInstallationVue> mission;
        private final ResultatIndicateurVue resultat;

        Calculee(Optional<TypeInstallationVue> mission, ResultatIndicateurVue resultat) {
            this.mission = mission;
            this.resultat = resultat;
        }

        Optional<TypeInstallationVue> mission() {
            return mission;
        }

        ResultatIndicateurVue resultat() {
            return resultat;
        }

        long numerateur() {
            return resultat.calcul().numerateur();
        }

        long denominateur() {
            return resultat.calcul().denominateur();
        }
    }
}
