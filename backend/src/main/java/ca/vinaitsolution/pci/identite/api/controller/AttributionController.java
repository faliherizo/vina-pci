package ca.vinaitsolution.pci.identite.api.controller;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.identite.api.dto.AttributionReponse;
import ca.vinaitsolution.pci.identite.api.dto.IdentifiantCreeReponse;
import ca.vinaitsolution.pci.identite.api.dto.NouvelleAttributionDemande;
import ca.vinaitsolution.pci.identite.api.mappeur.AccesMappeur;
import ca.vinaitsolution.pci.identite.application.commande.AttribuerRoleCommande;
import ca.vinaitsolution.pci.identite.application.commande.RetirerAttributionCommande;
import ca.vinaitsolution.pci.identite.application.commande.gestionnaire.AttribuerRoleGestionnaire;
import ca.vinaitsolution.pci.identite.application.commande.gestionnaire.RetirerAttributionGestionnaire;
import ca.vinaitsolution.pci.identite.application.requete.ListerAttributionsRequete;
import ca.vinaitsolution.pci.identite.application.requete.gestionnaire.ListerAttributionsGestionnaire;
import ca.vinaitsolution.pci.identite.domaine.valeur.AttributionId;
import ca.vinaitsolution.pci.identite.domaine.valeur.RoleId;
import ca.vinaitsolution.pci.identite.domaine.valeur.UtilisateurId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Attributions d'un utilisateur : liste, attribution d'un rôle (tenant ou installation), révocation (MT-07). */
@RestController
@RequestMapping(AttributionController.CHEMIN)
public class AttributionController {

    static final String CHEMIN = UtilisateurController.CHEMIN + "/{id}/attributions";
    static final String ROLE_REQUIS = "identite.attribution.role-requis";

    private final ContexteLocataire contexte;
    private final AttribuerRoleGestionnaire attribution;
    private final RetirerAttributionGestionnaire retrait;
    private final ListerAttributionsGestionnaire liste;

    public AttributionController(ContexteLocataire contexte, AttribuerRoleGestionnaire attribution,
                                 RetirerAttributionGestionnaire retrait, ListerAttributionsGestionnaire liste) {
        this.contexte = contexte;
        this.attribution = attribution;
        this.retrait = retrait;
        this.liste = liste;
    }

    @GetMapping
    @ReferentielBorne
    public List<AttributionReponse> lister(@PathVariable UUID id) {
        return liste.traiter(new ListerAttributionsRequete(contexte.locataireId(), new UtilisateurId(id))).stream()
                .map(AccesMappeur::attribution).toList();
    }

    @PostMapping
    public ResponseEntity<IdentifiantCreeReponse> attribuer(@PathVariable UUID id,
                                                            @RequestBody NouvelleAttributionDemande demande) {
        UUID role = Optional.ofNullable(demande.roleId())
                .orElseThrow(() -> ValidationEchouee.surLeChamp("roleId", ROLE_REQUIS));
        AttributionId attribuee = attribution.traiter(new AttribuerRoleCommande(contexte.locataireId(),
                new UtilisateurId(id), new RoleId(role), Optional.ofNullable(demande.installationId())));
        return ResponseEntity.created(URI.create(UtilisateurController.CHEMIN + "/" + id + "/attributions/"
                + attribuee.valeur())).body(new IdentifiantCreeReponse(attribuee.valeur()));
    }

    @PostMapping("/{attributionId}/retrait")
    public ResponseEntity<Void> retirer(@PathVariable UUID id, @PathVariable UUID attributionId) {
        retrait.traiter(new RetirerAttributionCommande(contexte.locataireId(), new UtilisateurId(id),
                new AttributionId(attributionId)));
        return ResponseEntity.noContent().build();
    }
}
