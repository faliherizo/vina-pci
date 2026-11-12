package ca.vinaitsolution.pci.eclosion.domaine.valeur;

import java.util.List;
import java.util.Objects;

/** Regroupement à investiguer (CA-1) : jamais une éclosion, seulement une proposition (règle 2). */
public record SignalRegroupement(RegleSignal regle, InstallationRef installation, List<CasRef> cas) {

    public SignalRegroupement {
        Objects.requireNonNull(regle, "regle");
        Objects.requireNonNull(installation, "installation");
        cas = List.copyOf(Objects.requireNonNull(cas, "cas"));
    }
}
