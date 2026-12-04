package ca.vinaitsolution.pci.analytique.api.controller;

import ca.vinaitsolution.pci.analytique.api.dto.ComparaisonCourbesDemande;
import ca.vinaitsolution.pci.analytique.api.dto.ComparaisonCourbesReponse;
import ca.vinaitsolution.pci.analytique.api.mappeur.ComparaisonCourbesMappeur;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.ComparerCourbesGestionnaire;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RestController;

/** Comparaison de courbes épidémiques (ST-35) : la même courbe l'année précédente, ou plusieurs installations de la portée. */
@RestController
public class ComparaisonCourbesController {

    private final ContexteLocataire contexte;
    private final ComparerCourbesGestionnaire comparaison;

    public ComparaisonCourbesController(ContexteLocataire contexte, ComparerCourbesGestionnaire comparaison) {
        this.contexte = contexte;
        this.comparaison = comparaison;
    }

    @GetMapping("/api/v1/analytique/courbe/comparaison")
    public ComparaisonCourbesReponse comparer(@ParameterObject @ModelAttribute ComparaisonCourbesDemande demande) {
        return comparaison.traiter(ComparaisonCourbesMappeur.requete(contexte.locataireId(), demande)).map(ComparaisonCourbesMappeur::reponse)
                .orElseThrow();
    }
}
