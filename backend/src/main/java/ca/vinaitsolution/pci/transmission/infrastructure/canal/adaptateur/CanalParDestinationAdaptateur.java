package ca.vinaitsolution.pci.transmission.infrastructure.canal.adaptateur;

import ca.vinaitsolution.pci.transmission.application.port.CanalTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.Charge;
import ca.vinaitsolution.pci.transmission.domaine.valeur.PatientTransmis;

import java.util.Map;
import java.util.Optional;

/**
 * Aiguille chaque envoi vers le canal de sa destination (ST-28) : SI-SPIN, système d'admission. Une destination sans canal est non
 * configurée : la transmission attend, rien n'est lu ni divulgué.
 */
public class CanalParDestinationAdaptateur implements CanalTransmission {

    private final Map<String, CanalTransmission> canaux;

    public CanalParDestinationAdaptateur(Map<String, CanalTransmission> canaux) {
        this.canaux = Map.copyOf(canaux);
    }

    @Override
    public boolean estConfiguree(String destination) {
        return canal(destination).filter(canal -> canal.estConfiguree(destination)).isPresent();
    }

    @Override
    public Resultat envoyer(String destination, Charge charge, PatientTransmis patient) {
        return canal(destination).map(canal -> canal.envoyer(destination, charge, patient))
                .orElseGet(() -> new Resultat(Issue.NON_CONFIGUREE, Optional.empty()));
    }

    private Optional<CanalTransmission> canal(String destination) {
        return Optional.ofNullable(canaux.get(destination));
    }
}
