package ca.vinaitsolution.pci.analytique.api.controller;

import ca.vinaitsolution.pci.analytique.api.dto.ResultatVentileDemande;
import ca.vinaitsolution.pci.analytique.api.dto.ResultatVentileReponse;
import ca.vinaitsolution.pci.analytique.api.mappeur.VentilationMappeur;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerIndicateurRequete;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerIndicateurVentileRequete;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.CalculerIndicateurVentileGestionnaire;
import ca.vinaitsolution.pci.analytique.domaine.exception.IndicateurIntrouvable;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;
import java.util.UUID;

/** Taux ventilé d'un indicateur par spécialité, médecin ou période financière (ST-16 b). */
@RestController
public class VentilationController {

    public static final String CHEMIN = IndicateurController.CHEMIN + "/{id}/resultat/ventilation";

    private final ContexteLocataire contexte;
    private final CalculerIndicateurVentileGestionnaire ventilation;

    public VentilationController(ContexteLocataire contexte, CalculerIndicateurVentileGestionnaire ventilation) {
        this.contexte = contexte;
        this.ventilation = ventilation;
    }

    @GetMapping(CHEMIN)
    public ResultatVentileReponse ventiler(@PathVariable UUID id, @ParameterObject @ModelAttribute ResultatVentileDemande demande) {
        CalculerIndicateurRequete calcul = new CalculerIndicateurRequete(contexte.locataireId(), id,
                Optional.ofNullable(demande.installationId()), Optional.ofNullable(demande.debut()), Optional.ofNullable(demande.fin()));
        return ventilation.traiter(new CalculerIndicateurVentileRequete(calcul, Optional.ofNullable(demande.axe()),
                Optional.ofNullable(demande.exerciceId()))).map(VentilationMappeur::resultat).orElseThrow(IndicateurIntrouvable::new);
    }
}
