package ca.vinaitsolution.pci.organisation.api.controller;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.organisation.api.dto.ClienteleUniteDemande;
import ca.vinaitsolution.pci.organisation.api.dto.IdentifiantCreeReponse;
import ca.vinaitsolution.pci.organisation.application.commande.AttribuerClienteleCommande;
import ca.vinaitsolution.pci.organisation.application.commande.gestionnaire.AttribuerClienteleGestionnaire;
import ca.vinaitsolution.pci.organisation.api.dto.NouvelleUniteDemande;
import ca.vinaitsolution.pci.organisation.api.dto.UniteReponse;
import ca.vinaitsolution.pci.organisation.api.mappeur.OrganisationMappeur;
import ca.vinaitsolution.pci.organisation.application.commande.CreerUniteCommande;
import ca.vinaitsolution.pci.organisation.application.commande.gestionnaire.CreerUniteGestionnaire;
import ca.vinaitsolution.pci.organisation.application.requete.ListerUnitesRequete;
import ca.vinaitsolution.pci.organisation.application.requete.gestionnaire.ListerUnitesGestionnaire;
import ca.vinaitsolution.pci.organisation.domaine.valeur.InstallationId;
import ca.vinaitsolution.pci.organisation.domaine.valeur.UniteId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Unités d'une installation (MT-03). */
@RestController
@RequestMapping("/api/v1/installations/{id}/unites")
public class UniteController {

    private final ContexteLocataire contexte;
    private final CreerUniteGestionnaire creation;
    private final ListerUnitesGestionnaire liste;
    private final AttribuerClienteleGestionnaire clientele;

    public UniteController(ContexteLocataire contexte, CreerUniteGestionnaire creation, ListerUnitesGestionnaire liste,
                           AttribuerClienteleGestionnaire clientele) {
        this.contexte = contexte;
        this.creation = creation;
        this.liste = liste;
        this.clientele = clientele;
    }

    @GetMapping
    @ReferentielBorne
    public List<UniteReponse> lister(@PathVariable UUID id) {
        return liste.traiter(new ListerUnitesRequete(contexte.locataireId(), new InstallationId(id))).stream()
                .map(OrganisationMappeur::unite).toList();
    }

    @PostMapping
    public ResponseEntity<IdentifiantCreeReponse> creer(@PathVariable UUID id, @RequestBody NouvelleUniteDemande demande) {
        UniteId unite = creation.traiter(new CreerUniteCommande(contexte.locataireId(), new InstallationId(id),
                demande.code(), demande.nom()));
        return ResponseEntity.created(URI.create("/api/v1/installations/" + id + "/unites/" + unite.valeur()))
                .body(new IdentifiantCreeReponse(unite.valeur()));
    }

    /** ST-36 b : clientèle de l'unité (valeur en vigueur du catalogue désigné), ou retrait. */
    @PutMapping("/{uniteId}/clientele")
    public ResponseEntity<Void> attribuerClientele(@PathVariable UUID id, @PathVariable UUID uniteId,
                                                   @RequestBody ClienteleUniteDemande demande) {
        clientele.traiter(new AttribuerClienteleCommande(contexte.locataireId(), new InstallationId(id), new UniteId(uniteId),
                Optional.ofNullable(demande.clienteleId())));
        return ResponseEntity.noContent().build();
    }
}
