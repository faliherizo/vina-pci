package ca.vinaitsolution.pci.patient.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.patient.api.dto.DefusionDemande;
import ca.vinaitsolution.pci.patient.api.dto.FusionReponse;
import ca.vinaitsolution.pci.patient.api.mappeur.FusionMappeur;
import ca.vinaitsolution.pci.patient.application.commande.DefusionnerPatientsCommande;
import ca.vinaitsolution.pci.patient.application.commande.gestionnaire.DefusionnerPatientsGestionnaire;
import ca.vinaitsolution.pci.patient.application.requete.ListerFusionsPatientRequete;
import ca.vinaitsolution.pci.patient.application.requete.gestionnaire.ListerFusionsPatientGestionnaire;
import ca.vinaitsolution.pci.patient.domaine.valeur.FusionId;
import ca.vinaitsolution.pci.patient.domaine.valeur.MotifDefusion;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Fusions de dossiers d'un patient (ST-38) : consultation depuis la fiche, défusion par le pilote. */
@RestController
public class FusionPatientsController {

    static final String CHEMIN = "/api/v1/patients/{id}/fusions";

    private final ContexteLocataire locataire;
    private final ContexteUtilisateur utilisateur;
    private final ListerFusionsPatientGestionnaire lister;
    private final DefusionnerPatientsGestionnaire defusionner;

    public FusionPatientsController(ContexteLocataire locataire, ContexteUtilisateur utilisateur, ListerFusionsPatientGestionnaire lister,
                                    DefusionnerPatientsGestionnaire defusionner) {
        this.locataire = locataire;
        this.utilisateur = utilisateur;
        this.lister = lister;
        this.defusionner = defusionner;
    }

    @GetMapping(CHEMIN)
    public List<FusionReponse> fusions(@PathVariable UUID id) {
        return lister.traiter(new ListerFusionsPatientRequete(locataire.locataireId(), new PatientId(id))).stream()
                .map(FusionMappeur::reponse).toList();
    }

    @PostMapping(CHEMIN + "/{fusionId}/defusion")
    public ResponseEntity<Void> defusionner(@PathVariable UUID id, @PathVariable UUID fusionId,
                                            @RequestBody(required = false) DefusionDemande demande) {
        MotifDefusion motif = new MotifDefusion(Optional.ofNullable(demande).map(DefusionDemande::motif).orElse(null));
        defusionner.traiter(new DefusionnerPatientsCommande(locataire.locataireId(),
                new DefusionnerPatientsCommande.Cible(new PatientId(id), new FusionId(fusionId)), utilisateur.acteur(), motif));
        return ResponseEntity.noContent().build();
    }
}
