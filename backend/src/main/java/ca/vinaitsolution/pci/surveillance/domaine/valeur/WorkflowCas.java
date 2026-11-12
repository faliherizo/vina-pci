package ca.vinaitsolution.pci.surveillance.domaine.valeur;

import ca.vinaitsolution.pci.surveillance.domaine.exception.EtatsNonDesignes;

import java.util.Objects;
import java.util.Optional;

/**
 * Workflow minimal des cas (ST-02, ADR) : catalogues des états et des motifs désignés par le tenant, puis état initial et
 * transitions. Aucun état n'est nommé par le code (ADR 0005). Changer de catalogue des états efface les règles, qui le citaient.
 */
public record WorkflowCas(Optional<CatalogueRef> etats, Optional<CatalogueRef> motifs, Optional<ReglesWorkflow> regles) {

    public WorkflowCas {
        Objects.requireNonNull(etats, "etats");
        Objects.requireNonNull(motifs, "motifs");
        Objects.requireNonNull(regles, "regles");
    }

    public static WorkflowCas vide() {
        return new WorkflowCas(Optional.empty(), Optional.empty(), Optional.empty());
    }

    public WorkflowCas avecCatalogues(Optional<CatalogueRef> nouveauxEtats, Optional<CatalogueRef> nouveauxMotifs) {
        return new WorkflowCas(nouveauxEtats, nouveauxMotifs, nouveauxEtats.equals(etats) ? regles : Optional.empty());
    }

    public WorkflowCas avecRegles(ReglesWorkflow nouvelles) {
        if (etats.isEmpty()) {
            throw new EtatsNonDesignes();
        }
        return new WorkflowCas(etats, motifs, Optional.of(nouvelles));
    }

    /** Une décision n'est possible qu'avec des règles et un catalogue des motifs (règle 5). */
    public boolean estOperationnel() {
        return regles.isPresent() && motifs.isPresent();
    }
}
