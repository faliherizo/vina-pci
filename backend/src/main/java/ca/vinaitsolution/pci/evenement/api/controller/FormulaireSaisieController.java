package ca.vinaitsolution.pci.evenement.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.evenement.api.dto.FormulaireSaisieReponse;
import ca.vinaitsolution.pci.evenement.api.mappeur.EvenementMappeur;
import ca.vinaitsolution.pci.evenement.application.requete.ListerFormulairesSaisieRequete;
import ca.vinaitsolution.pci.evenement.application.requete.gestionnaire.ListerFormulairesSaisieGestionnaire;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Formulaires publiés proposés à la saisie d'un événement (MT-06 b). */
@RestController
public class FormulaireSaisieController {

    private final ContexteLocataire contexte;
    private final ListerFormulairesSaisieGestionnaire liste;

    public FormulaireSaisieController(ContexteLocataire contexte, ListerFormulairesSaisieGestionnaire liste) {
        this.contexte = contexte;
        this.liste = liste;
    }

    @GetMapping("/api/v1/evenements/formulaires")
    public List<FormulaireSaisieReponse> lister() {
        return liste.traiter(new ListerFormulairesSaisieRequete(contexte.locataireId())).stream()
                .map(vue -> EvenementMappeur.formulaire(vue.formulaire(), vue.options())).toList();
    }
}
