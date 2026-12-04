package ca.vinaitsolution.pci.analytique.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.PorteeAnalytiqueGestionnaire;
import ca.vinaitsolution.pci.analytique.application.mappeur.IndicateurVueMappeur;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerIndicateurRequete;
import ca.vinaitsolution.pci.analytique.application.vue.ResultatIndicateurVue;
import ca.vinaitsolution.pci.analytique.domaine.entite.Indicateur;
import ca.vinaitsolution.pci.analytique.domaine.port.IndicateurRepository;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Denominateur;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Formule;
import ca.vinaitsolution.pci.analytique.domaine.valeur.IndicateurId;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Periode;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Taux;
import ca.vinaitsolution.pci.analytique.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.exposition.application.port.RepertoireDenominateurs;
import ca.vinaitsolution.pci.exposition.application.vue.PeriodeDenominateurVue;
import ca.vinaitsolution.pci.surveillance.application.port.StatistiquesCas;
import ca.vinaitsolution.pci.surveillance.application.vue.FiltreStatistiquesVue;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Calcule un indicateur pour une installation et une période (ST-08, CA-1, CA-5) : cas du programme aux états retenus, sur le
 * dénominateur choisi, multipliés ; installation hors portée : 404 ; indicateur absent : vide (404).
 */
public class CalculerIndicateurGestionnaire {

    public static final String INSTALLATION_REQUISE = "analytique.installation.requise";

    private final IndicateurRepository indicateurs;
    private final StatistiquesCas statistiques;
    private final RepertoireDenominateurs denominateurs;
    private final PorteeAnalytiqueGestionnaire portee;

    public CalculerIndicateurGestionnaire(IndicateurRepository indicateurs, StatistiquesCas statistiques,
                                          RepertoireDenominateurs denominateurs, PorteeAnalytiqueGestionnaire portee) {
        this.indicateurs = indicateurs;
        this.statistiques = statistiques;
        this.denominateurs = denominateurs;
        this.portee = portee;
    }

    public Optional<ResultatIndicateurVue> traiter(CalculerIndicateurRequete requete) {
        UUID installation = requete.installation()
                .orElseThrow(() -> ValidationEchouee.surLeChamp("installationId", INSTALLATION_REQUISE));
        Periode periode = Periode.saisie(requete.debut(), requete.fin());
        return indicateurs.charger(requete.locataire(), new IndicateurId(requete.indicateur()))
                .map(indicateur -> resultat(requete.locataire(), indicateur, installation, periode));
    }

    private ResultatIndicateurVue resultat(LocataireId locataire, Indicateur indicateur, UUID installation, Periode periode) {
        Optional<Set<UUID>> perimetre = portee.perimetre(Optional.of(installation));
        Formule formule = indicateur.formule();
        long numerateur = statistiques.compter(locataire, new FiltreStatistiquesVue(formule.programme().valeur(), perimetre,
                periode.debut(), periode.fin()), formule.etats().stream().map(ValeurRef::valeur).collect(Collectors.toSet()));
        PeriodeDenominateurVue cible = new PeriodeDenominateurVue(installation.toString(), periode.debut(), periode.fin());
        long denominateur = switch (formule.denominateur()) {
            case Denominateur.PatientsJours patientsJours -> denominateurs.patientsJours(locataire, cible);
            case Denominateur.Exposition exposition -> denominateurs.exposition(locataire, cible, exposition.type().valeur().toString());
        };
        Taux taux = new Taux(numerateur, denominateur, formule.multiplicateur());
        return new ResultatIndicateurVue(IndicateurVueMappeur.vue(indicateur), Optional.of(installation), periode.debut(), periode.fin(),
                new ResultatIndicateurVue.Calcul(numerateur, denominateur, taux.valeur()));
    }
}
