package ca.vinaitsolution.pci.analytique.api.controller;

import ca.vinaitsolution.pci.analytique.api.dto.TranchesAgeDemande;
import ca.vinaitsolution.pci.analytique.api.dto.TranchesAgeReponse;
import ca.vinaitsolution.pci.analytique.application.commande.DefinirTranchesAgeCommande;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.DefinirTranchesAgeGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.LireTranchesAgeRequete;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.LireTranchesAgeGestionnaire;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

/** Tranches d'âge du tenant (ST-36 b, C-68) : lecture, définition. */
@RestController
@RequestMapping(TranchesAgeController.CHEMIN)
public class TranchesAgeController {

    public static final String CHEMIN = "/api/v1/analytique/tranches-age";

    private final ContexteLocataire contexte;
    private final LireTranchesAgeGestionnaire lecture;
    private final DefinirTranchesAgeGestionnaire definition;

    public TranchesAgeController(ContexteLocataire contexte, LireTranchesAgeGestionnaire lecture, DefinirTranchesAgeGestionnaire definition) {
        this.contexte = contexte;
        this.lecture = lecture;
        this.definition = definition;
    }

    @GetMapping
    public TranchesAgeReponse lire() {
        return new TranchesAgeReponse(lecture.traiter(new LireTranchesAgeRequete(contexte.locataireId())).bornes());
    }

    @PostMapping
    public ResponseEntity<Void> definir(@RequestBody TranchesAgeDemande demande) {
        definition.traiter(new DefinirTranchesAgeCommande(contexte.locataireId(), Objects.requireNonNullElse(demande.bornes(), List.<Integer>of())
                .stream().filter(Objects::nonNull).toList()));
        return ResponseEntity.noContent().build();
    }
}
