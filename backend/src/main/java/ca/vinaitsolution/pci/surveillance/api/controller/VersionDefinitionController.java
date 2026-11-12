package ca.vinaitsolution.pci.surveillance.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.surveillance.api.dto.NumeroVersionReponse;
import ca.vinaitsolution.pci.surveillance.api.dto.PublicationDemande;
import ca.vinaitsolution.pci.surveillance.api.dto.VersionDemande;
import ca.vinaitsolution.pci.surveillance.api.mappeur.SurveillanceMappeur;
import ca.vinaitsolution.pci.surveillance.application.commande.PublierVersionCommande;
import ca.vinaitsolution.pci.surveillance.application.commande.RedigerVersionCommande;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.PublierVersionGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.RedigerVersionGestionnaire;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Version;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;
import java.util.UUID;

/** Brouillon et publication d'une définition (ST-03, règles 2 et 7) : l'auteur et l'approbateur sont les sujets des jetons. */
@RestController
@RequestMapping("/api/v1/surveillance/definitions/{id}")
public class VersionDefinitionController {

    private final ContexteLocataire contexte;
    private final ContexteUtilisateur utilisateur;
    private final RedigerVersionGestionnaire redaction;
    private final PublierVersionGestionnaire publication;

    public VersionDefinitionController(ContexteLocataire contexte, ContexteUtilisateur utilisateur,
                                       RedigerVersionGestionnaire redaction, PublierVersionGestionnaire publication) {
        this.contexte = contexte;
        this.utilisateur = utilisateur;
        this.redaction = redaction;
        this.publication = publication;
    }

    @PostMapping("/versions")
    public NumeroVersionReponse rediger(@PathVariable UUID id, @RequestBody VersionDemande demande) {
        int numero = redaction.traiter(new RedigerVersionCommande(contexte.locataireId(), id,
                SurveillanceMappeur.criteres(demande.criteres()), utilisateur.acteur()));
        return new NumeroVersionReponse(numero, null);
    }

    @PostMapping("/publication")
    public NumeroVersionReponse publier(@PathVariable UUID id, @RequestBody PublicationDemande demande) {
        Version publiee = publication.traiter(new PublierVersionCommande(contexte.locataireId(), id,
                Optional.ofNullable(demande.effetDu()), utilisateur.acteur()));
        return new NumeroVersionReponse(publiee.numero(), publiee.publication().orElseThrow().effetDu());
    }
}
