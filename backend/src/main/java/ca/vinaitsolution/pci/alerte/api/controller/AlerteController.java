package ca.vinaitsolution.pci.alerte.api.controller;

import ca.vinaitsolution.pci.alerte.api.dto.AlerteReponse;
import ca.vinaitsolution.pci.alerte.api.mappeur.AlerteMappeur;
import ca.vinaitsolution.pci.alerte.application.commande.AccuserAlerteCommande;
import ca.vinaitsolution.pci.alerte.application.commande.gestionnaire.AccuserAlerteGestionnaire;
import ca.vinaitsolution.pci.alerte.application.requete.ListerAlertesRequete;
import ca.vinaitsolution.pci.alerte.application.requete.gestionnaire.ListerAlertesGestionnaire;
import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/** File des alertes porteur de la portée (ST-05, CA-1, CA-6) et accusé de réception (CA-3). */
@RestController
@RequestMapping("/api/v1/alertes")
public class AlerteController {

    private final ContexteLocataire contexte;
    private final ContexteUtilisateur utilisateur;
    private final ListerAlertesGestionnaire liste;
    private final AccuserAlerteGestionnaire accuse;

    public AlerteController(ContexteLocataire contexte, ContexteUtilisateur utilisateur, ListerAlertesGestionnaire liste,
                            AccuserAlerteGestionnaire accuse) {
        this.contexte = contexte;
        this.utilisateur = utilisateur;
        this.liste = liste;
        this.accuse = accuse;
    }

    @GetMapping
    public PageReponse<AlerteReponse> lister(@RequestParam(defaultValue = "true") boolean enAttente,
                                             @RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "" + Pagination.TAILLE_PAR_DEFAUT) int taille) {
        return AlerteMappeur.alertes(liste.traiter(new ListerAlertesRequete(contexte.locataireId(), enAttente,
                new Pagination(page, taille))));
    }

    @PostMapping("/{id}/accuse")
    public ResponseEntity<Void> accuser(@PathVariable UUID id) {
        accuse.traiter(new AccuserAlerteCommande(contexte.locataireId(), id, utilisateur.acteur()));
        return ResponseEntity.noContent().build();
    }
}
