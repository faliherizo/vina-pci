package ca.vinaitsolution.pci.transmission.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.transmission.application.commande.DistribuerTransmissionsCommande;
import ca.vinaitsolution.pci.transmission.application.port.CanalTransmission;
import ca.vinaitsolution.pci.transmission.domaine.entite.Transmission;
import ca.vinaitsolution.pci.transmission.domaine.port.TransmissionRepository;

import java.time.Instant;
import java.util.List;

/** Distribue un lot de transmissions échues du tenant (ST-07 a, règle 3, CA-2) : chaque issue du canal fixe la suite. */
public class DistribuerTransmissionsGestionnaire {

    public static final int LOT = 50;
    static final String REFUS_SANS_MOTIF = "refus-sans-motif";

    private final TransmissionRepository transmissions;
    private final CanalTransmission canal;
    private final Horloge horloge;

    public DistribuerTransmissionsGestionnaire(TransmissionRepository transmissions, CanalTransmission canal, Horloge horloge) {
        this.transmissions = transmissions;
        this.canal = canal;
        this.horloge = horloge;
    }

    public int traiter(DistribuerTransmissionsCommande commande) {
        List<Transmission> lot = transmissions.aDistribuer(commande.locataire(), horloge.maintenant(), LOT);
        lot.forEach(this::distribuer);
        return lot.size();
    }

    private void distribuer(Transmission transmission) {
        CanalTransmission.Resultat resultat = canal.envoyer(transmission.identite().destination().name(), transmission.identite().charge());
        Instant maintenant = horloge.maintenant();
        switch (resultat.issue()) {
            case ACCEPTEE -> transmission.transmise(maintenant);
            case INDISPONIBLE -> transmission.indisponible(maintenant);
            case NON_CONFIGUREE -> transmission.nonConfiguree(maintenant);
            case REFUSEE -> transmission.refusee(resultat.motif().orElse(REFUS_SANS_MOTIF), maintenant);
        }
        transmissions.mettreAJour(transmission);
    }
}
