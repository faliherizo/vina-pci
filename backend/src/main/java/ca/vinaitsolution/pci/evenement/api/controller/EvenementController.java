package ca.vinaitsolution.pci.evenement.api.controller;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.evenement.api.dto.EvenementDemande;
import ca.vinaitsolution.pci.evenement.api.dto.EvenementReponse;
import ca.vinaitsolution.pci.evenement.api.dto.IdentifiantEvenementReponse;
import ca.vinaitsolution.pci.evenement.api.mappeur.EvenementMappeur;
import ca.vinaitsolution.pci.evenement.application.commande.SaisirEvenementCommande;
import ca.vinaitsolution.pci.evenement.application.commande.gestionnaire.SaisirEvenementGestionnaire;
import ca.vinaitsolution.pci.evenement.application.requete.ListerEvenementsRequete;
import ca.vinaitsolution.pci.evenement.application.requete.gestionnaire.ListerEvenementsGestionnaire;
import ca.vinaitsolution.pci.evenement.application.vue.EvenementAfficheVue;
import ca.vinaitsolution.pci.evenement.application.vue.SaisieEvenementVue;
import ca.vinaitsolution.pci.evenement.domaine.valeur.EvenementId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/** Événements de la fiche patient (MT-06 b) : lecture paginée, saisie. */
@RestController
@RequestMapping("/api/v1/patients/{patient}/evenements")
public class EvenementController {

    private final ContexteLocataire contexte;
    private final ContexteUtilisateur utilisateur;
    private final ListerEvenementsGestionnaire liste;
    private final SaisirEvenementGestionnaire saisie;

    public EvenementController(ContexteLocataire contexte, ContexteUtilisateur utilisateur, ListerEvenementsGestionnaire liste,
                               SaisirEvenementGestionnaire saisie) {
        this.contexte = contexte;
        this.utilisateur = utilisateur;
        this.liste = liste;
        this.saisie = saisie;
    }

    @GetMapping
    public PageReponse<EvenementReponse> lister(@PathVariable UUID patient, @RequestParam(defaultValue = "1") int page,
                                                @RequestParam(defaultValue = "10") int taille) {
        Page<EvenementAfficheVue> lus = liste.traiter(new ListerEvenementsRequete(contexte.locataireId(), patient, new Pagination(page, taille)));
        return new PageReponse<>(lus.elements().stream().map(EvenementMappeur::evenement).toList(), lus.page(), lus.taille(), lus.total(),
                lus.totalPages());
    }

    @PostMapping
    public ResponseEntity<IdentifiantEvenementReponse> saisir(@PathVariable UUID patient, @RequestBody EvenementDemande demande) {
        EvenementId cree = saisie.traiter(new SaisirEvenementCommande(contexte.locataireId(), patient, new SaisieEvenementVue(
                Optional.ofNullable(demande.formulaireId()), Optional.ofNullable(demande.installationId()), Optional.ofNullable(demande.moment()),
                Objects.requireNonNullElse(demande.valeurs(), Map.<String, String>of()).entrySet().stream()
                        .filter(entree -> entree.getValue() != null)
                        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue))), utilisateur.acteur()));
        return ResponseEntity.created(URI.create("/api/v1/patients/" + patient + "/evenements/" + cree.valeur()))
                .body(new IdentifiantEvenementReponse(cree.valeur()));
    }
}
