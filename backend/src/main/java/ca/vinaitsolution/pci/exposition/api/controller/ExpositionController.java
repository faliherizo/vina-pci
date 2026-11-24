package ca.vinaitsolution.pci.exposition.api.controller;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.exposition.api.dto.ExpositionDemande;
import ca.vinaitsolution.pci.exposition.api.dto.ExpositionReponse;
import ca.vinaitsolution.pci.exposition.api.dto.IdentifiantExpositionReponse;
import ca.vinaitsolution.pci.exposition.api.mappeur.ExpositionMappeur;
import ca.vinaitsolution.pci.exposition.application.commande.DeclarerExpositionCommande;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.DeclarerExpositionGestionnaire;
import ca.vinaitsolution.pci.exposition.application.requete.ListerExpositionsRequete;
import ca.vinaitsolution.pci.exposition.application.requete.gestionnaire.ListerExpositionsGestionnaire;
import ca.vinaitsolution.pci.exposition.application.vue.SaisieExpositionVue;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ExpositionId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.Optional;
import java.util.UUID;

/** Expositions d'un patient (ST-03 bis, règle 1) : liste et déclaration. */
@RestController
@RequestMapping(ExpositionController.CHEMIN)
public class ExpositionController {

    public static final String CHEMIN = "/api/v1/patients/{patient}/expositions";

    private final ContexteLocataire contexte;
    private final ContexteUtilisateur utilisateur;
    private final ListerExpositionsGestionnaire liste;
    private final DeclarerExpositionGestionnaire declaration;

    public ExpositionController(ContexteLocataire contexte, ContexteUtilisateur utilisateur, ListerExpositionsGestionnaire liste,
                                DeclarerExpositionGestionnaire declaration) {
        this.contexte = contexte;
        this.utilisateur = utilisateur;
        this.liste = liste;
        this.declaration = declaration;
    }

    @GetMapping
    public PageReponse<ExpositionReponse> lister(@PathVariable UUID patient, @RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "" + Pagination.TAILLE_PAR_DEFAUT) int taille) {
        return ExpositionMappeur.expositions(liste.traiter(new ListerExpositionsRequete(contexte.locataireId(), patient,
                new Pagination(page, taille))));
    }

    @PostMapping
    public ResponseEntity<IdentifiantExpositionReponse> declarer(@PathVariable UUID patient, @RequestBody ExpositionDemande demande) {
        ExpositionId creee = declaration.traiter(new DeclarerExpositionCommande(contexte.locataireId(), patient,
                new SaisieExpositionVue(Optional.ofNullable(demande.typeId()), Optional.ofNullable(demande.installationId()),
                        Optional.ofNullable(demande.debut()), new SaisieExpositionVue.PrecisionsSaisies(Optional.ofNullable(demande.chirurgienCode()),
                        Optional.ofNullable(demande.chirurgienNom()), Optional.ofNullable(demande.typeChirurgie()))), utilisateur.acteur()));
        return ResponseEntity.created(URI.create("/api/v1/patients/" + patient + "/expositions/" + creee.valeur()))
                .body(new IdentifiantExpositionReponse(creee.valeur()));
    }
}
