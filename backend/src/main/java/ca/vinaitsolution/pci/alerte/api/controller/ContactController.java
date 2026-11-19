package ca.vinaitsolution.pci.alerte.api.controller;

import ca.vinaitsolution.pci.alerte.api.dto.ContactReponse;
import ca.vinaitsolution.pci.alerte.api.dto.SuiviContactsDemande;
import ca.vinaitsolution.pci.alerte.api.dto.SuiviContactsReponse;
import ca.vinaitsolution.pci.alerte.application.commande.MettreContactsSousSuiviCommande;
import ca.vinaitsolution.pci.alerte.application.commande.gestionnaire.MettreContactsSousSuiviGestionnaire;
import ca.vinaitsolution.pci.alerte.application.requete.RechercherContactsRequete;
import ca.vinaitsolution.pci.alerte.application.requete.gestionnaire.RechercherContactsGestionnaire;
import ca.vinaitsolution.pci.alerte.application.vue.SaisiePortageVue;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Recherche des contacts d'un patient index et mise sous suivi (ST-17). */
@RestController
@RequestMapping(ContactController.CHEMIN)
public class ContactController {

    static final String CHEMIN = "/api/v1/alertes/contacts";

    private final ContexteLocataire contexte;
    private final ContexteUtilisateur utilisateur;
    private final RechercherContactsGestionnaire recherche;
    private final MettreContactsSousSuiviGestionnaire suivi;

    public ContactController(ContexteLocataire contexte, ContexteUtilisateur utilisateur, RechercherContactsGestionnaire recherche,
                             MettreContactsSousSuiviGestionnaire suivi) {
        this.contexte = contexte;
        this.utilisateur = utilisateur;
        this.recherche = recherche;
        this.suivi = suivi;
    }

    @GetMapping
    public List<ContactReponse> rechercher(@RequestParam UUID patient,
                                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime debut,
                                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin,
                                           @RequestParam(required = false) Integer minutesMinimales) {
        return recherche.traiter(new RechercherContactsRequete(contexte.locataireId(), patient, debut, fin, minutesMinimales)).stream()
                .map(vue -> new ContactReponse(vue.patientId(), vue.minutes(), vue.estSuivi(), vue.expositions().stream()
                        .map(exposition -> new ContactReponse.Exposition(exposition.installationId(), exposition.uniteId(), exposition.debut(), exposition.fin(),
                                exposition.minutes())).toList())).toList();
    }

    @PostMapping("/suivis")
    public SuiviContactsReponse mettreSousSuivi(@RequestBody SuiviContactsDemande demande) {
        return new SuiviContactsReponse(suivi.traiter(new MettreContactsSousSuiviCommande(contexte.locataireId(), demande.patients(),
                new SaisiePortageVue(Optional.ofNullable(demande.agentId()), Optional.ofNullable(demande.debut()),
                        Optional.ofNullable(demande.casId())), utilisateur.acteur())));
    }
}
