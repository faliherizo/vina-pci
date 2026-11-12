package ca.vinaitsolution.pci.exposition.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.exposition.api.dto.DenominateursReponse;
import ca.vinaitsolution.pci.exposition.api.mappeur.ExpositionMappeur;
import ca.vinaitsolution.pci.exposition.application.requete.CalculerDenominateursRequete;
import ca.vinaitsolution.pci.exposition.application.requete.gestionnaire.CalculerDenominateursGestionnaire;
import ca.vinaitsolution.pci.exposition.domaine.exception.InstallationIntrouvable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/** Dénominateurs d'une installation sur une période (ST-03 bis, règle 4, CA-3) ; hors portée : 404 (CA-5). */
@RestController
public class DenominateursController {

    private final ContexteLocataire contexte;
    private final CalculerDenominateursGestionnaire calcul;

    public DenominateursController(ContexteLocataire contexte, CalculerDenominateursGestionnaire calcul) {
        this.contexte = contexte;
        this.calcul = calcul;
    }

    @GetMapping("/api/v1/expositions/denominateurs")
    public DenominateursReponse calculer(@RequestParam UUID installationId, @RequestParam(required = false) LocalDate debut,
                                         @RequestParam(required = false) LocalDate fin) {
        return calcul.traiter(new CalculerDenominateursRequete(contexte.locataireId(), installationId, Optional.ofNullable(debut),
                Optional.ofNullable(fin))).map(ExpositionMappeur::denominateurs).orElseThrow(InstallationIntrouvable::new);
    }
}
