package ca.vinaitsolution.pci.patient.api.controller;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.patient.api.dto.NouveauPatientDemande;
import ca.vinaitsolution.pci.patient.api.dto.PatientCreeReponse;
import ca.vinaitsolution.pci.patient.api.dto.PatientReponse;
import ca.vinaitsolution.pci.patient.api.dto.PatientResumeReponse;
import ca.vinaitsolution.pci.patient.api.dto.RecherchePatientsDemande;
import ca.vinaitsolution.pci.patient.api.mappeur.PatientMappeur;
import ca.vinaitsolution.pci.patient.api.mappeur.RecherchePatientsMappeur;
import ca.vinaitsolution.pci.patient.application.commande.gestionnaire.CreerPatientGestionnaire;
import ca.vinaitsolution.pci.patient.application.requete.ConsulterPatientRequete;
import ca.vinaitsolution.pci.patient.application.requete.RechercherPatientsRequete;
import ca.vinaitsolution.pci.patient.application.requete.gestionnaire.ConsulterPatientGestionnaire;
import ca.vinaitsolution.pci.patient.application.requete.gestionnaire.RechercherPatientsGestionnaire;
import ca.vinaitsolution.pci.patient.domaine.exception.PatientIntrouvable;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

/** Patients (ST-13, UI-31/UI-32) : création, fiche, recherche. Traduit HTTP ⇄ commande/requête, sans règle métier. */
@RestController
@RequestMapping("/api/v1/patients")
public class PatientController {

    private final ContexteLocataire locataire;
    private final CreerPatientGestionnaire creation;
    private final ConsulterPatientGestionnaire consultation;
    private final RechercherPatientsGestionnaire recherche;

    public PatientController(ContexteLocataire locataire, CreerPatientGestionnaire creation,
                             ConsulterPatientGestionnaire consultation, RechercherPatientsGestionnaire recherche) {
        this.locataire = locataire;
        this.creation = creation;
        this.consultation = consultation;
        this.recherche = recherche;
    }

    @PostMapping
    public ResponseEntity<PatientCreeReponse> creer(@RequestBody NouveauPatientDemande demande) {
        PatientId id = creation.traiter(PatientMappeur.commande(locataire.locataireId(), demande));
        return ResponseEntity.created(URI.create("/api/v1/patients/" + id.valeur()))
                .body(new PatientCreeReponse(id.valeur()));
    }

    @GetMapping("/{id}")
    public PatientReponse consulter(@PathVariable UUID id) {
        return consultation.traiter(new ConsulterPatientRequete(locataire.locataireId(), new PatientId(id)))
                .map(PatientMappeur::reponse)
                .orElseThrow(PatientIntrouvable::new);
    }

    /** Critères dans le corps : une valeur d'identifiant ne doit jamais figurer dans une URL. */
    @PostMapping("/recherches")
    public PageReponse<PatientResumeReponse> rechercher(@RequestBody RecherchePatientsDemande demande) {
        return PatientMappeur.page(recherche.traiter(new RechercherPatientsRequete(locataire.locataireId(),
                RecherchePatientsMappeur.criteres(demande))));
    }
}
