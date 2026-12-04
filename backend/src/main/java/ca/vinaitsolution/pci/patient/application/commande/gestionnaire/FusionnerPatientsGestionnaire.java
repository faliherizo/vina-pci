package ca.vinaitsolution.pci.patient.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.patient.application.commande.FusionnerPatientsCommande;
import ca.vinaitsolution.pci.patient.domaine.entite.FusionPatients;
import ca.vinaitsolution.pci.patient.domaine.port.FusionRepository;
import ca.vinaitsolution.pci.patient.domaine.service.ResolutionSurvivant;
import ca.vinaitsolution.pci.patient.domaine.valeur.FusionId;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;

import java.util.Optional;

/**
 * Applique une fusion sans validation humaine (réponse 76 de l'addenda 03 : la validation est faite dans le système source).
 * Les deux dossiers sont ramenés à leur survivant final : une fusion déjà acquise est sans effet et aucune boucle n'est possible.
 */
public class FusionnerPatientsGestionnaire {

    private final FusionRepository fusions;
    private final ResolutionSurvivant resolution;
    private final Horloge horloge;
    private final GenerateurIdentifiant generateur;

    public FusionnerPatientsGestionnaire(FusionRepository fusions, Horloge horloge, GenerateurIdentifiant generateur) {
        this.fusions = fusions;
        this.resolution = new ResolutionSurvivant(fusions);
        this.horloge = horloge;
        this.generateur = generateur;
    }

    /** La fusion créée, ou rien si les deux dossiers étaient déjà réunis. */
    public Optional<FusionId> traiter(FusionnerPatientsCommande commande) {
        PatientId survivant = resolution.survivant(commande.locataire(), commande.survivant());
        PatientId absorbe = resolution.survivant(commande.locataire(), commande.absorbe());
        if (survivant.equals(absorbe)) {
            return Optional.empty();
        }
        FusionPatients fusion = FusionPatients.appliquer(commande.locataire(), new FusionId(generateur.nouveau()),
                new FusionPatients.Parties(survivant, absorbe), new FusionPatients.Application(commande.origine(), horloge.maintenant()));
        fusions.ajouter(fusion);
        return Optional.of(fusion.id());
    }
}
