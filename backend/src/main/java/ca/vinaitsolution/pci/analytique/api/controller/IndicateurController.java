package ca.vinaitsolution.pci.analytique.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.analytique.api.dto.IdentifiantIndicateurReponse;
import ca.vinaitsolution.pci.analytique.api.dto.IndicateurDemande;
import ca.vinaitsolution.pci.analytique.api.dto.IndicateurReponse;
import ca.vinaitsolution.pci.analytique.api.mappeur.AnalytiqueMappeur;
import ca.vinaitsolution.pci.analytique.application.commande.CreerIndicateurCommande;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.CreerIndicateurGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.ListerIndicateursRequete;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.ListerIndicateursGestionnaire;
import ca.vinaitsolution.pci.analytique.application.vue.SaisieIndicateurVue;
import ca.vinaitsolution.pci.analytique.domaine.valeur.IndicateurId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Indicateurs du tenant (ST-08, règles 1 et 5) : liste et création. */
@RestController
@RequestMapping(IndicateurController.CHEMIN)
public class IndicateurController {

    public static final String CHEMIN = "/api/v1/analytique/indicateurs";

    private final ContexteLocataire contexte;
    private final ContexteUtilisateur utilisateur;
    private final ListerIndicateursGestionnaire liste;
    private final CreerIndicateurGestionnaire creation;

    public IndicateurController(ContexteLocataire contexte, ContexteUtilisateur utilisateur, ListerIndicateursGestionnaire liste,
                                CreerIndicateurGestionnaire creation) {
        this.contexte = contexte;
        this.utilisateur = utilisateur;
        this.liste = liste;
        this.creation = creation;
    }

    @GetMapping
    public List<IndicateurReponse> lister() {
        return liste.traiter(new ListerIndicateursRequete(contexte.locataireId())).stream().map(AnalytiqueMappeur::indicateur).toList();
    }

    @PostMapping
    public ResponseEntity<IdentifiantIndicateurReponse> creer(@RequestBody IndicateurDemande demande) {
        IndicateurId cree = creation.traiter(new CreerIndicateurCommande(contexte.locataireId(), new SaisieIndicateurVue(
                Optional.ofNullable(demande.code()), Objects.requireNonNullElse(demande.libelles(), Map.of()),
                AnalytiqueMappeur.formule(demande.formule())), utilisateur.acteur()));
        return ResponseEntity.created(URI.create(CHEMIN + "/" + cree.valeur())).body(new IdentifiantIndicateurReponse(cree.valeur()));
    }
}
