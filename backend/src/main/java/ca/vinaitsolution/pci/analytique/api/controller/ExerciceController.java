package ca.vinaitsolution.pci.analytique.api.controller;

import ca.vinaitsolution.pci.analytique.api.dto.ExerciceDemande;
import ca.vinaitsolution.pci.analytique.api.dto.ExerciceReponse;
import ca.vinaitsolution.pci.analytique.api.dto.GenerationPeriodesDemande;
import ca.vinaitsolution.pci.analytique.api.dto.IdentifiantExerciceReponse;
import ca.vinaitsolution.pci.analytique.api.dto.PeriodeFinanciereReponse;
import ca.vinaitsolution.pci.analytique.api.mappeur.VentilationMappeur;
import ca.vinaitsolution.pci.analytique.application.requete.GenererPeriodesRequete;
import ca.vinaitsolution.pci.analytique.application.requete.ListerExercicesRequete;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.DefinirExerciceGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.GenererPeriodesGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.ListerExercicesGestionnaire;
import ca.vinaitsolution.pci.analytique.domaine.valeur.ExerciceId;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

/** Calendrier financier du tenant (ST-16 b, règle 11) : exercices, enregistrement, proposition de périodes. */
@RestController
@RequestMapping(ExerciceController.CHEMIN)
public class ExerciceController {

    public static final String CHEMIN = "/api/v1/analytique/exercices";

    private final ContexteLocataire contexte;
    private final ListerExercicesGestionnaire lister;
    private final DefinirExerciceGestionnaire definir;
    private final GenererPeriodesGestionnaire generer;

    public ExerciceController(ContexteLocataire contexte, ListerExercicesGestionnaire lister, DefinirExerciceGestionnaire definir,
                              GenererPeriodesGestionnaire generer) {
        this.contexte = contexte;
        this.lister = lister;
        this.definir = definir;
        this.generer = generer;
    }

    @GetMapping
    public List<ExerciceReponse> lister() {
        return lister.traiter(new ListerExercicesRequete(contexte.locataireId())).stream()
                .map(VentilationMappeur::exercice).toList();
    }

    /** Création ou remplacement des périodes de l'exercice du même nom : l'identifiant de l'exercice est rendu. */
    @PostMapping
    public IdentifiantExerciceReponse definir(@RequestBody ExerciceDemande demande) {
        ExerciceId id = definir.traiter(VentilationMappeur.commande(contexte.locataireId(), demande));
        return new IdentifiantExerciceReponse(id.valeur());
    }

    @GetMapping("/generation")
    public List<PeriodeFinanciereReponse> generer(@ParameterObject @ModelAttribute GenerationPeriodesDemande demande) {
        return generer.traiter(new GenererPeriodesRequete(Optional.ofNullable(demande.strategie()),
                Optional.ofNullable(demande.debut()))).stream().map(VentilationMappeur::periode).toList();
    }
}
