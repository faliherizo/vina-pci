package ca.vinaitsolution.pci.alerte.api.controller;

import ca.vinaitsolution.pci.alerte.api.dto.IdentifiantPortageReponse;
import ca.vinaitsolution.pci.alerte.api.dto.PortageDemande;
import ca.vinaitsolution.pci.alerte.api.dto.PortageReponse;
import ca.vinaitsolution.pci.alerte.api.mappeur.AlerteMappeur;
import ca.vinaitsolution.pci.alerte.application.commande.DeclarerPortageCommande;
import ca.vinaitsolution.pci.alerte.application.requete.ListerPortagesRequete;
import ca.vinaitsolution.pci.alerte.application.requete.gestionnaire.ListerPortagesGestionnaire;
import ca.vinaitsolution.pci.alerte.application.vue.SaisiePortageVue;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PortageId;
import ca.vinaitsolution.pci.alerte.application.commande.gestionnaire.DeclarerPortageGestionnaire;
import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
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

/** Portages d'un patient (ST-05, règles 1 et 5) : liste et déclaration. */
@RestController
@RequestMapping(PortageController.CHEMIN)
public class PortageController {

    public static final String CHEMIN = "/api/v1/patients/{patient}/portages";

    private final ContexteLocataire contexte;
    private final ContexteUtilisateur utilisateur;
    private final ListerPortagesGestionnaire liste;
    private final DeclarerPortageGestionnaire declaration;

    public PortageController(ContexteLocataire contexte, ContexteUtilisateur utilisateur, ListerPortagesGestionnaire liste,
                             DeclarerPortageGestionnaire declaration) {
        this.contexte = contexte;
        this.utilisateur = utilisateur;
        this.liste = liste;
        this.declaration = declaration;
    }

    @GetMapping
    public PageReponse<PortageReponse> lister(@PathVariable UUID patient, @RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "" + Pagination.TAILLE_PAR_DEFAUT) int taille) {
        return AlerteMappeur.portages(liste.traiter(new ListerPortagesRequete(contexte.locataireId(), patient,
                new Pagination(page, taille))));
    }

    @PostMapping
    public ResponseEntity<IdentifiantPortageReponse> declarer(@PathVariable UUID patient, @RequestBody PortageDemande demande) {
        PortageId cree = declaration.traiter(new DeclarerPortageCommande(contexte.locataireId(), patient,
                new SaisiePortageVue(Optional.ofNullable(demande.agentId()), Optional.ofNullable(demande.debut()),
                        Optional.ofNullable(demande.casId())), utilisateur.acteur()));
        return ResponseEntity.created(URI.create("/api/v1/patients/" + patient + "/portages/" + cree.valeur()))
                .body(new IdentifiantPortageReponse(cree.valeur()));
    }
}
