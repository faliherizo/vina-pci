package ca.vinaitsolution.pci.surveillance.api.mappeur;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.surveillance.api.dto.CasDetailReponse;
import ca.vinaitsolution.pci.surveillance.api.dto.CasReponse;
import ca.vinaitsolution.pci.surveillance.api.dto.ReglesWorkflowDemande;
import ca.vinaitsolution.pci.surveillance.api.dto.SaisieCasDemande;
import ca.vinaitsolution.pci.surveillance.application.commande.DefinirReglesWorkflowCommande;
import ca.vinaitsolution.pci.surveillance.application.vue.SaisieCasVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CasDetailVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CasVue;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Cas, décisions et workflow ⇄ DTO de l'API (ST-02). */
public final class CasMappeur {

    static final String VERSION_REQUISE = "surveillance.cas.version-requise";

    private CasMappeur() {
    }

    public static PageReponse<CasReponse> page(Page<CasVue> page) {
        return new PageReponse<>(page.elements().stream().map(CasMappeur::cas).toList(), page.page(), page.taille(), page.total(),
                page.totalPages());
    }

    public static CasDetailReponse detail(CasDetailVue vue) {
        return new CasDetailReponse(cas(vue.cas()), vue.decisions().stream().map(decision -> new CasDetailReponse.DecisionReponse(
                decision.id(), decision.transition().departId(), decision.transition().arriveeId(), decision.motifId(),
                decision.auteur(), decision.decideLe(), decision.numeroVersion().orElse(null))).toList());
    }

    /** Version lue, exigée par toute correction ou décision (CA-4). */
    public static int version(Integer version) {
        if (version == null) {
            throw ValidationEchouee.surLeChamp("version", VERSION_REQUISE);
        }
        return version;
    }

    public static SaisieCasVue saisie(SaisieCasDemande demande) {
        return new SaisieCasVue(Optional.ofNullable(demande.programmeId()), Optional.ofNullable(demande.installationId()),
                Optional.ofNullable(demande.debut()));
    }

    /** Transitions absentes : liste vide ; une transition incomplète est refusée sur le champ {@code transitions}. */
    public static List<DefinirReglesWorkflowCommande.TransitionSaisie> transitions(ReglesWorkflowDemande demande) {
        return Objects.requireNonNullElse(demande.transitions(), List.<ReglesWorkflowDemande.TransitionDemande>of()).stream()
                .map(transition -> new DefinirReglesWorkflowCommande.TransitionSaisie(transition.departId(), transition.arriveeId()))
                .toList();
    }

    private static CasReponse cas(CasVue vue) {
        return new CasReponse(vue.id(), vue.patientId(), vue.constat().programmeId(), vue.constat().installationId().orElse(null),
                vue.constat().debut(), vue.origine().signaleLe(), vue.origine().detection()
                .map(detection -> new CasReponse.DetectionReponse(detection.definitionId(), detection.numeroVersion(),
                        detection.resultatId())).orElse(null), vue.origine().declarePar().orElse(null),
                vue.suivi().etatId().orElse(null), vue.suivi().version(), vue.constat().acquisition(),
                vue.origine().reprisDe().orElse(null));
    }
}
