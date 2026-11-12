package ca.vinaitsolution.pci.analytique.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.analytique.api.dto.ResultatDemande;
import ca.vinaitsolution.pci.analytique.api.dto.ResultatIndicateurReponse;
import ca.vinaitsolution.pci.analytique.api.mappeur.AnalytiqueMappeur;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerIndicateurRequete;
import ca.vinaitsolution.pci.analytique.application.requete.ExporterResultatRequete;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.CalculerIndicateurGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.ExporterResultatGestionnaire;
import ca.vinaitsolution.pci.analytique.domaine.exception.IndicateurIntrouvable;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;
import java.util.UUID;

/** Résultat d'un indicateur pour une installation et une période (ST-08, CA-1) et son export (EF-009). */
@RestController
public class ResultatIndicateurController {

    private final ContexteLocataire contexte;
    private final CalculerIndicateurGestionnaire calcul;
    private final ExporterResultatGestionnaire export;

    public ResultatIndicateurController(ContexteLocataire contexte, CalculerIndicateurGestionnaire calcul,
                                        ExporterResultatGestionnaire export) {
        this.contexte = contexte;
        this.calcul = calcul;
        this.export = export;
    }

    @GetMapping(IndicateurController.CHEMIN + "/{id}/resultat")
    public ResultatIndicateurReponse calculer(@PathVariable UUID id, @ParameterObject @ModelAttribute ResultatDemande demande) {
        return calcul.traiter(requete(id, demande)).map(AnalytiqueMappeur::resultat).orElseThrow(IndicateurIntrouvable::new);
    }

    @GetMapping(IndicateurController.CHEMIN + "/{id}/resultat/export")
    public ResponseEntity<byte[]> exporter(@PathVariable UUID id, @ParameterObject @ModelAttribute ResultatDemande demande) {
        return export.traiter(new ExporterResultatRequete(requete(id, demande), Optional.ofNullable(demande.format())))
                .map(AnalytiqueMappeur::fichier).orElseThrow(IndicateurIntrouvable::new);
    }

    private CalculerIndicateurRequete requete(UUID id, ResultatDemande demande) {
        return new CalculerIndicateurRequete(contexte.locataireId(), id, Optional.ofNullable(demande.installationId()), Optional.ofNullable(demande.debut()),
                Optional.ofNullable(demande.fin()));
    }
}
