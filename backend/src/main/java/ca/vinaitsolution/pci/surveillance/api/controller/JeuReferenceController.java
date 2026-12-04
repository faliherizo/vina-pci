package ca.vinaitsolution.pci.surveillance.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.surveillance.api.dto.ImportJeuReferenceReponse;
import ca.vinaitsolution.pci.surveillance.api.dto.JeuReferenceReponse;
import ca.vinaitsolution.pci.surveillance.application.commande.ImporterJeuReferenceCommande;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.ImporterJeuReferenceGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.requete.ConsulterJeuReferenceRequete;
import ca.vinaitsolution.pci.surveillance.application.requete.gestionnaire.ConsulterJeuReferenceGestionnaire;
import ca.vinaitsolution.pci.surveillance.domaine.exception.JeuReferenceAbsent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Jeu de définitions de référence maintenu par l'éditeur (ST-31) : comparaison aux définitions du tenant, import en brouillons. */
@RestController
@RequestMapping("/api/v1/surveillance/jeu-reference")
public class JeuReferenceController {

    private final ContexteLocataire contexte;
    private final ConsulterJeuReferenceGestionnaire consultation;
    private final ImporterJeuReferenceGestionnaire importation;

    public JeuReferenceController(ContexteLocataire contexte, ConsulterJeuReferenceGestionnaire consultation,
                                  ImporterJeuReferenceGestionnaire importation) {
        this.contexte = contexte;
        this.consultation = consultation;
        this.importation = importation;
    }

    @GetMapping
    public JeuReferenceReponse consulter() {
        return consultation.traiter(new ConsulterJeuReferenceRequete(contexte.locataireId()))
                .map(jeu -> new JeuReferenceReponse(jeu.revision(), jeu.definitions().stream()
                        .map(definition -> new JeuReferenceReponse.DefinitionReference(definition.code(), definition.libelles(),
                                definition.etat().name(), definition.manquants())).toList()))
                .orElseThrow(JeuReferenceAbsent::new);
    }

    @PostMapping("/import")
    public ImportJeuReferenceReponse importer() {
        return new ImportJeuReferenceReponse(importation.traiter(new ImporterJeuReferenceCommande(contexte.locataireId())));
    }
}
