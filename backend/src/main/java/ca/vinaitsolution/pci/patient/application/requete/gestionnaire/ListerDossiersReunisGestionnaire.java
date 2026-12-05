package ca.vinaitsolution.pci.patient.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.patient.application.requete.ListerDossiersReunisRequete;
import ca.vinaitsolution.pci.patient.domaine.port.FusionRepository;
import ca.vinaitsolution.pci.patient.domaine.service.ReunionDossiers;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;

import java.util.List;

/**
 * Dossiers réunis sous un dossier, lui en tête (ST-38 b, ADR 0047). Aucun contrôle d'existence : un dossier inconnu ou d'un autre
 * tenant ne réunit que lui-même, et la lecture du module consommateur répond 404 comme avant. Liste bornée par nature : les dossiers
 * d'une même personne fusionnés par le système source (quelques-uns), sur au plus 64 générations.
 */
public class ListerDossiersReunisGestionnaire {

    private final ReunionDossiers reunion;

    public ListerDossiersReunisGestionnaire(FusionRepository fusions) {
        this.reunion = new ReunionDossiers(fusions);
    }

    @ReferentielBorne
    public List<PatientId> traiter(ListerDossiersReunisRequete requete) {
        return reunion.dossiers(requete.locataire(), requete.patient());
    }
}
