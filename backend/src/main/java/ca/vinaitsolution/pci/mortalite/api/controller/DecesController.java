package ca.vinaitsolution.pci.mortalite.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.mortalite.api.dto.DecesDemande;
import ca.vinaitsolution.pci.mortalite.api.dto.DecesPatientReponse;
import ca.vinaitsolution.pci.mortalite.api.dto.IdentifiantDecesReponse;
import ca.vinaitsolution.pci.mortalite.api.mappeur.DecesMappeur;
import ca.vinaitsolution.pci.mortalite.application.commande.DeclarerDecesCommande;
import ca.vinaitsolution.pci.mortalite.application.commande.gestionnaire.DeclarerDecesGestionnaire;
import ca.vinaitsolution.pci.mortalite.application.requete.LireDecesRequete;
import ca.vinaitsolution.pci.mortalite.application.requete.gestionnaire.LireDecesGestionnaire;
import ca.vinaitsolution.pci.mortalite.application.vue.SaisieDecesVue;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.DecesId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.Optional;
import java.util.UUID;

/** Décès d'un patient (ST-22, règle 1) : lecture du décès actif et déclaration. */
@RestController
@RequestMapping(DecesController.CHEMIN)
public class DecesController {

    public static final String CHEMIN = "/api/v1/patients/{patient}/deces";

    private final ContexteLocataire contexte;
    private final ContexteUtilisateur utilisateur;
    private final LireDecesGestionnaire lecture;
    private final DeclarerDecesGestionnaire declaration;

    public DecesController(ContexteLocataire contexte, ContexteUtilisateur utilisateur, LireDecesGestionnaire lecture,
                           DeclarerDecesGestionnaire declaration) {
        this.contexte = contexte;
        this.utilisateur = utilisateur;
        this.lecture = lecture;
        this.declaration = declaration;
    }

    @GetMapping
    public DecesPatientReponse lire(@PathVariable UUID patient) {
        return new DecesPatientReponse(lecture.traiter(new LireDecesRequete(contexte.locataireId(), patient)).map(DecesMappeur::deces)
                .orElse(null));
    }

    @PostMapping
    public ResponseEntity<IdentifiantDecesReponse> declarer(@PathVariable UUID patient, @RequestBody DecesDemande demande) {
        DecesId cree = declaration.traiter(new DeclarerDecesCommande(contexte.locataireId(), patient, new SaisieDecesVue(
                Optional.ofNullable(demande.installationId()), Optional.ofNullable(demande.date()), Optional.ofNullable(demande.cause()),
                Optional.ofNullable(demande.imputabilite())), utilisateur.acteur()));
        return ResponseEntity.created(URI.create("/api/v1/patients/" + patient + "/deces/" + cree.valeur()))
                .body(new IdentifiantDecesReponse(cree.valeur()));
    }
}
