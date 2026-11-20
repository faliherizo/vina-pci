package ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.PublicateurEvenements;
import ca.vinaitsolution.pci.surveillance.domaine.evenement.CasDecide;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.application.commande.DeciderCasCommande;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Cas;
import ca.vinaitsolution.pci.surveillance.domaine.exception.WorkflowAbsent;
import ca.vinaitsolution.pci.surveillance.domaine.port.ParametresSurveillanceRepository;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DecisionCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DecisionId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PermissionSurveillance;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.WorkflowCas;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Décision humaine sur un cas (ST-02, CA-1 à CA-4, règles 1 à 5) : cas visible dans la portée de validation, workflow
 * opérationnel, état d'arrivée et motif en vigueur des catalogues désignés, puis transition et version vérifiées par le domaine.
 */
public class DeciderCasGestionnaire {

    static final String ETAT_REQUIS = "surveillance.cas.etat-requis";
    static final String ETAT_INCONNU = "surveillance.cas.etat-inconnu";
    static final String MOTIF_REQUIS = "surveillance.cas.motif-requis";
    static final String MOTIF_INCONNU = "surveillance.cas.motif-inconnu";

    private final ContexteCasGestionnaire contexte;
    private final ParametresSurveillanceRepository parametres;
    private final ValeursDesigneesGestionnaire valeurs;
    private final Services services;

    /** Services techniques injectés : identifiants, horloge, publication de la décision (ST-07 a). */
    public record Services(GenerateurIdentifiant generateur, Horloge horloge, PublicateurEvenements publicateur) {
    }

    public DeciderCasGestionnaire(ContexteCasGestionnaire contexte, ParametresSurveillanceRepository parametres,
                                  ValeursDesigneesGestionnaire valeurs, Services services) {
        this.contexte = contexte;
        this.parametres = parametres;
        this.valeurs = valeurs;
        this.services = services;
    }

    public void traiter(DeciderCasCommande commande) {
        LocataireId locataire = commande.locataire();
        Cas cas = contexte.chargerVisible(locataire, commande.cas(), PermissionSurveillance.VALIDER);
        WorkflowCas workflow = parametres.charger(locataire).workflow();
        if (!workflow.estOperationnel()) {
            throw new WorkflowAbsent();
        }
        exigerChoix(locataire, workflow, commande.choix());
        DecisionCas decision = cas.decider(new DecisionCas.Demande(new DecisionId(services.generateur().nouveau()),
                new ValeurRef(commande.choix().etat().orElseThrow()), new DecisionCas.Motivation(
                new ValeurRef(commande.choix().motif().orElseThrow()), commande.auteur(), services.horloge().maintenant())),
                workflow.regles().orElseThrow(), commande.version());
        contexte.depot().mettreAJour(cas, Optional.of(decision));
        services.publicateur().publier(new CasDecide(locataire, cas.id().valeur(), cas.identite().patient().valeur(),
                new CasDecide.Constat(cas.constat().programme().valeur(),
                cas.constat().installation().map(installation -> installation.valeur()), cas.constat().debut()),
                commande.choix().etat().orElseThrow(), decision.motivation().decideLe()));
    }

    private void exigerChoix(LocataireId locataire, WorkflowCas workflow, DeciderCasCommande.Choix choix) {
        List<ErreurChamp> erreurs = Stream.of(
                erreur(choix.etat(), valeurs.enVigueur(locataire, workflow.etats()), new ErreurChamp("etatId", ETAT_REQUIS),
                        new ErreurChamp("etatId", ETAT_INCONNU)),
                erreur(choix.motif(), valeurs.enVigueur(locataire, workflow.motifs()), new ErreurChamp("motifId", MOTIF_REQUIS),
                        new ErreurChamp("motifId", MOTIF_INCONNU))).flatMap(Optional::stream).toList();
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
    }

    private static Optional<ErreurChamp> erreur(Optional<UUID> choisi, Set<UUID> admis, ErreurChamp requis,
                                                ErreurChamp inconnu) {
        if (choisi.isEmpty()) {
            return Optional.of(requis);
        }
        return admis.contains(choisi.get()) ? Optional.empty() : Optional.of(inconnu);
    }
}
