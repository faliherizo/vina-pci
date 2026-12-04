package ca.vinaitsolution.pci.integration.domaine.valeur;

import java.util.List;
import java.util.Objects;

/**
 * Fusion de dossiers (ADT A40, ST-38) : PID désigne le dossier survivant, MRG-1 les identifiants du dossier absorbé. Le PV1 est
 * facultatif dans ce message et n'est pas lu.
 */
public record MessageFusion(String evenement, String controle, PatientTransmis survivant, List<PatientTransmis.Identifiant> absorbe)
        implements MessageHl7 {

    public MessageFusion {
        Objects.requireNonNull(evenement, "evenement");
        Objects.requireNonNull(controle, "controle");
        Objects.requireNonNull(survivant, "survivant");
        absorbe = List.copyOf(absorbe);
    }

    @Override
    public String toString() {
        return "MessageFusion[evenement=" + evenement + ", controle=" + controle + ", absorbe=" + absorbe + "]";
    }
}
