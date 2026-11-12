package ca.vinaitsolution.pci.eclosion.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.eclosion.api.dto.ClotureDemande;
import ca.vinaitsolution.pci.eclosion.api.dto.RattachementDemande;
import ca.vinaitsolution.pci.eclosion.application.commande.CloturerEclosionCommande;
import ca.vinaitsolution.pci.eclosion.application.commande.RattacherCasCommande;
import ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire.CloturerEclosionGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire.RattacherCasGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.vue.SaisieRattachementVue;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;
import java.util.UUID;

/** Suivi d'une éclosion ouverte (ST-06) : rattachement d'un cas (règle 2), clôture (règle 3). */
@RestController
@RequestMapping(EclosionController.CHEMIN + "/{id}")
public class SuiviEclosionController {

    private final ContexteLocataire contexte;
    private final ContexteUtilisateur utilisateur;
    private final RattacherCasGestionnaire rattachement;
    private final CloturerEclosionGestionnaire cloture;

    public SuiviEclosionController(ContexteLocataire contexte, ContexteUtilisateur utilisateur,
                                   RattacherCasGestionnaire rattachement, CloturerEclosionGestionnaire cloture) {
        this.contexte = contexte;
        this.utilisateur = utilisateur;
        this.rattachement = rattachement;
        this.cloture = cloture;
    }

    @PostMapping("/cas")
    public ResponseEntity<Void> rattacher(@PathVariable UUID id, @RequestBody RattachementDemande demande) {
        rattachement.traiter(new RattacherCasCommande(contexte.locataireId(), id, new SaisieRattachementVue(
                Optional.ofNullable(demande.casId()), Optional.ofNullable(demande.justification())), utilisateur.acteur()));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/cloture")
    public ResponseEntity<Void> cloturer(@PathVariable UUID id, @RequestBody ClotureDemande demande) {
        cloture.traiter(new CloturerEclosionCommande(contexte.locataireId(), id, Optional.ofNullable(demande.fin()),
                utilisateur.acteur()));
        return ResponseEntity.noContent().build();
    }
}
