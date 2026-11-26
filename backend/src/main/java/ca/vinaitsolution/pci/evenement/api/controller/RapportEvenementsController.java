package ca.vinaitsolution.pci.evenement.api.controller;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.evenement.api.dto.RapportEvenementsReponse;
import ca.vinaitsolution.pci.evenement.api.mappeur.RapportEvenementsMappeur;
import ca.vinaitsolution.pci.evenement.application.requete.RapporterEvenementsRequete;
import ca.vinaitsolution.pci.evenement.application.requete.gestionnaire.RapporterEvenementsGestionnaire;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Rapport des événements d'un formulaire (ST-19, A.4.12, A.1.2.7) : répartition par la valeur d'un champ (ex. type de complication)
 * pour une installation et une période. Installation hors portée : rapport vide.
 */
@RestController
public class RapportEvenementsController {

    private final ContexteLocataire contexte;
    private final RapporterEvenementsGestionnaire rapport;

    public RapportEvenementsController(ContexteLocataire contexte, RapporterEvenementsGestionnaire rapport) {
        this.contexte = contexte;
        this.rapport = rapport;
    }

    /** Critères liés aux paramètres de même nom. */
    public record CriteresRapportEvenements(UUID formulaireId, String champ, UUID installationId,
                                            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
                                            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin, Integer page, Integer taille) {
    }

    @GetMapping("/api/v1/evenements/rapport")
    public RapportEvenementsReponse rapporter(@ParameterObject CriteresRapportEvenements demande) {
        Pagination pagination = new Pagination(demande.page() == null ? 1 : demande.page(),
                demande.taille() == null ? Pagination.TAILLE_PAR_DEFAUT : demande.taille());
        return rapport.traiter(new RapporterEvenementsRequete(contexte.locataireId(), demande.formulaireId(), demande.champ(), demande.installationId(),
                demande.debut(), demande.fin(), pagination)).map(RapportEvenementsMappeur::reponse).orElseGet(() -> RapportEvenementsMappeur.vide(pagination));
    }
}
