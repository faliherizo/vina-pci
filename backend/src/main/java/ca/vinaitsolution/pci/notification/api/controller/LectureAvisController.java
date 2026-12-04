package ca.vinaitsolution.pci.notification.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.notification.application.commande.MarquerAvisLuCommande;
import ca.vinaitsolution.pci.notification.application.commande.ToutMarquerLuCommande;
import ca.vinaitsolution.pci.notification.application.commande.gestionnaire.MarquerAvisLuGestionnaire;
import ca.vinaitsolution.pci.notification.application.commande.gestionnaire.ToutMarquerLuGestionnaire;
import ca.vinaitsolution.pci.notification.domaine.valeur.AvisId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/** Lecture des avis par l'utilisateur connecté (ST-32, R-3) : un avis, ou tous ceux émis jusqu'à maintenant. */
@RestController
@RequestMapping(AvisController.CHEMIN)
public class LectureAvisController {

    private final ContexteLocataire locataire;
    private final ContexteUtilisateur utilisateur;
    private final MarquerAvisLuGestionnaire un;
    private final ToutMarquerLuGestionnaire tous;

    public LectureAvisController(ContexteLocataire locataire, ContexteUtilisateur utilisateur, MarquerAvisLuGestionnaire un,
                                 ToutMarquerLuGestionnaire tous) {
        this.locataire = locataire;
        this.utilisateur = utilisateur;
        this.un = un;
        this.tous = tous;
    }

    @PostMapping("/{id}/lecture")
    public ResponseEntity<Void> lire(@PathVariable UUID id) {
        un.traiter(new MarquerAvisLuCommande(locataire.locataireId(), utilisateur.acteur(), new AvisId(id)));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/lecture")
    public ResponseEntity<Void> toutLire() {
        tous.traiter(new ToutMarquerLuCommande(locataire.locataireId(), utilisateur.acteur()));
        return ResponseEntity.noContent().build();
    }
}
