package ca.vinaitsolution.pci.patient.infrastructure.publication.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.port.EquivalencesPatients;
import ca.vinaitsolution.pci.patient.application.requete.ListerDossiersReunisRequete;
import ca.vinaitsolution.pci.patient.application.requete.gestionnaire.ListerDossiersReunisGestionnaire;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

/** Implémente le port publié des équivalences en déléguant à la requête du module (ST-38 b). */
@Component
public class EquivalencesPatientsAdaptateur implements EquivalencesPatients {

    private final ListerDossiersReunisGestionnaire reunis;

    public EquivalencesPatientsAdaptateur(ListerDossiersReunisGestionnaire reunis) {
        this.reunis = reunis;
    }

    @Override
    public List<String> dossiersReunis(LocataireId locataire, String patient) {
        return reunis.traiter(new ListerDossiersReunisRequete(locataire, new PatientId(UUID.fromString(patient)))).stream()
                .map(dossier -> dossier.valeur().toString()).toList();
    }
}
