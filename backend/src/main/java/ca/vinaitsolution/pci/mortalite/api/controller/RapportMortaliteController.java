package ca.vinaitsolution.pci.mortalite.api.controller;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.mortalite.api.dto.RapportMortaliteReponse;
import ca.vinaitsolution.pci.mortalite.api.mappeur.DecesMappeur;
import ca.vinaitsolution.pci.mortalite.application.critere.CriteresMortalite;
import ca.vinaitsolution.pci.mortalite.application.requete.RapporterMortaliteRequete;
import ca.vinaitsolution.pci.mortalite.application.requete.gestionnaire.RapporterMortaliteGestionnaire;
import ca.vinaitsolution.pci.mortalite.domaine.exception.InstallationIntrouvable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/** Rapport de mortalité (ST-22, A.4.6, A.4.8) : période, installation facultative, page ; 404 sur une installation hors portée. */
@RestController
public class RapportMortaliteController {

    private final ContexteLocataire contexte;
    private final RapporterMortaliteGestionnaire rapport;

    public RapportMortaliteController(ContexteLocataire contexte, RapporterMortaliteGestionnaire rapport) {
        this.contexte = contexte;
        this.rapport = rapport;
    }

    @GetMapping("/api/v1/mortalite/rapport")
    public RapportMortaliteReponse rapporter(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
                                             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin,
                                             @RequestParam(required = false) UUID installationId,
                                             @RequestParam(defaultValue = "1") int page) {
        return rapport.traiter(new RapporterMortaliteRequete(contexte.locataireId(), new CriteresMortalite(Optional.ofNullable(debut),
                        Optional.ofNullable(fin), Optional.ofNullable(installationId), new Pagination(page, Pagination.TAILLE_PAR_DEFAUT))))
                .map(DecesMappeur::rapport).orElseThrow(InstallationIntrouvable::new);
    }
}
