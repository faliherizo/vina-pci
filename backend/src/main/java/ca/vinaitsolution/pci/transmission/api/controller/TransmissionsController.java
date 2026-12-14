package ca.vinaitsolution.pci.transmission.api.controller;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.transmission.api.dto.TransmissionReponse;
import ca.vinaitsolution.pci.transmission.application.commande.SaisirTransmissionCommande;
import ca.vinaitsolution.pci.transmission.application.commande.gestionnaire.SaisirTransmissionGestionnaire;
import ca.vinaitsolution.pci.transmission.application.requete.ListerTransmissionsRequete;
import ca.vinaitsolution.pci.transmission.application.requete.gestionnaire.ListerTransmissionsGestionnaire;
import ca.vinaitsolution.pci.transmission.application.vue.TransmissionVue;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;
import java.util.UUID;

/**
 * File des transmissions du tenant, de la plus récente à la plus ancienne (ST-07 a, règle 4), filtrable sur un statut et une
 * destination ; saisie manuelle d'une déclaration dans SI-SPIN (ST-76).
 */
@RestController
@RequestMapping("/api/v1/transmissions")
public class TransmissionsController {

    private final ContexteLocataire contexte;
    private final ContexteUtilisateur utilisateur;
    private final ListerTransmissionsGestionnaire liste;
    private final SaisirTransmissionGestionnaire saisie;

    public TransmissionsController(ContexteLocataire contexte, ContexteUtilisateur utilisateur, ListerTransmissionsGestionnaire liste,
                                   SaisirTransmissionGestionnaire saisie) {
        this.contexte = contexte;
        this.utilisateur = utilisateur;
        this.liste = liste;
        this.saisie = saisie;
    }

    @GetMapping
    public PageReponse<TransmissionReponse> lister(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "20") int taille,
                                                   @RequestParam(required = false) String statut,
                                                   @RequestParam(required = false) String destination) {
        Page<TransmissionVue> lues = liste.traiter(new ListerTransmissionsRequete(contexte.locataireId(), Optional.ofNullable(statut),
                Optional.ofNullable(destination), new Pagination(page, taille)));
        return new PageReponse<>(lues.elements().stream().map(TransmissionsController::reponse).toList(), lues.page(), lues.taille(), lues.total(),
                lues.totalPages());
    }

    /** Déclaration saisie à la main dans SI-SPIN par la personne authentifiée (ST-76, CA-4). */
    @PostMapping("/{id}/saisie")
    public ResponseEntity<Void> saisir(@PathVariable UUID id) {
        saisie.traiter(new SaisirTransmissionCommande(contexte.locataireId(), id, utilisateur.acteur()));
        return ResponseEntity.noContent().build();
    }

    private static TransmissionReponse reponse(TransmissionVue vue) {
        return new TransmissionReponse(vue.id(), vue.destination(), vue.objet().nature(), vue.objet().id(),
                vue.objet().patient().orElse(null), vue.etat().statut(),
                vue.etat().tentatives(), vue.etat().prochainEssai(), vue.etat().motif().orElse(null), vue.prepareeLe());
    }
}
