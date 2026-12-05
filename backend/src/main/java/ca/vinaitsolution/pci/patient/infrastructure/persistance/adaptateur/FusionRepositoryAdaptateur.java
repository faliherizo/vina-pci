package ca.vinaitsolution.pci.patient.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.patient.domaine.entite.FusionPatients;
import ca.vinaitsolution.pci.patient.domaine.port.FusionRepository;
import ca.vinaitsolution.pci.patient.domaine.valeur.FusionId;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.depot.FusionPatientsDepot;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.jpa.FusionPatientsJpa;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.mappeur.FusionPatientsMappeur;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Fusions en Spring Data JPA (ADR 0039, ADR 0041), toujours restreintes au tenant. */
@Repository
public class FusionRepositoryAdaptateur implements FusionRepository {

    private final FusionPatientsDepot depot;
    private final PorteeLocataire portee;

    public FusionRepositoryAdaptateur(FusionPatientsDepot depot, PorteeLocataire portee) {
        this.depot = depot;
        this.portee = portee;
    }

    @Override
    @Transactional
    public void ajouter(FusionPatients fusion) {
        portee.appliquer(fusion.locataire());
        depot.save(FusionPatientsMappeur.versJpa(fusion));
    }

    @Override
    @Transactional
    public void enregistrer(FusionPatients fusion) {
        portee.appliquer(fusion.locataire());
        depot.findById(new FusionPatientsJpa.Cle(fusion.locataire().valeur(), fusion.id().valeur()))
                .ifPresent(ligne -> fusion.historique().defusion()
                        .ifPresent(defusion -> ligne.defaire(FusionPatientsMappeur.defusionJpa(defusion))));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<FusionPatients> trouver(LocataireId locataire, FusionId id) {
        portee.appliquer(locataire);
        return depot.findById(new FusionPatientsJpa.Cle(locataire.valeur(), id.valeur())).map(FusionPatientsMappeur::versDomaine);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<FusionPatients> activeAbsorbant(LocataireId locataire, PatientId absorbe) {
        portee.appliquer(locataire);
        return depot.activeAbsorbant(locataire.valeur(), absorbe.valeur()).map(FusionPatientsMappeur::versDomaine);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PatientId> absorbesActifs(LocataireId locataire, Set<PatientId> survivants) {
        if (survivants.isEmpty()) {
            return List.of();
        }
        portee.appliquer(locataire);
        return depot.absorbesActifs(locataire.valeur(), survivants.stream().map(PatientId::valeur).toList()).stream()
                .map(PatientId::new).toList();
    }
}
