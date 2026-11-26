package ca.vinaitsolution.pci.analytique.api.controller;

import ca.vinaitsolution.pci.analytique.api.dto.VentilationParPeriodeDemande;
import ca.vinaitsolution.pci.analytique.api.dto.VentilationParPeriodeReponse;
import ca.vinaitsolution.pci.analytique.api.mappeur.VentilationMappeur;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerIndicateurRequete;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerIndicateurVentileRequete;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.CalculerVentilationParPeriodeGestionnaire;
import ca.vinaitsolution.pci.analytique.domaine.exception.IndicateurIntrouvable;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;
import java.util.UUID;

/** Taux ventilé d'un indicateur croisé avec les périodes financières d'un exercice (ST-27). */
@RestController
public class VentilationParPeriodeController {

    public static final String CHEMIN = VentilationController.CHEMIN + "/periodes";

    private final ContexteLocataire contexte;
    private final CalculerVentilationParPeriodeGestionnaire croisement;

    public VentilationParPeriodeController(ContexteLocataire contexte, CalculerVentilationParPeriodeGestionnaire croisement) {
        this.contexte = contexte;
        this.croisement = croisement;
    }

    @GetMapping(CHEMIN)
    public VentilationParPeriodeReponse croiser(@PathVariable UUID id,
                                                @ParameterObject @ModelAttribute VentilationParPeriodeDemande demande) {
        CalculerIndicateurRequete calcul = new CalculerIndicateurRequete(contexte.locataireId(), id,
                Optional.ofNullable(demande.installationId()), Optional.empty(), Optional.empty());
        return croisement.traiter(new CalculerIndicateurVentileRequete(calcul, Optional.ofNullable(demande.axe()),
                Optional.ofNullable(demande.exerciceId()))).map(VentilationMappeur::parPeriode).orElseThrow(IndicateurIntrouvable::new);
    }
}
