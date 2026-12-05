package ca.vinaitsolution.pci.analytique.api.controller;

import ca.vinaitsolution.pci.analytique.api.dto.FluxCasDemande;
import ca.vinaitsolution.pci.analytique.api.dto.FluxIndicateurDemande;
import ca.vinaitsolution.pci.analytique.api.mappeur.AnalytiqueMappeur;
import ca.vinaitsolution.pci.analytique.application.commande.ExporterCasCommande;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.ExporterCasGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerIndicateurRequete;
import ca.vinaitsolution.pci.analytique.application.requete.ExporterResultatRequete;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.ExporterResultatGestionnaire;
import ca.vinaitsolution.pci.analytique.application.vue.DemandeExportCasVue;
import ca.vinaitsolution.pci.analytique.domaine.exception.IndicateurIntrouvable;
import ca.vinaitsolution.pci.analytique.domaine.valeur.FormatFichier;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;
import java.util.UUID;

/**
 * Flux d'extraction lus par Excel (Power Query, « À partir du Web ») et Power BI (ST-45, ADR 0049, B.2.5) : tables à plat en CSV, en
 * lecture seule (GET), ouvertes à une clé d'extraction comme à une session. Toujours dé-identifiés : pseudonyme par extraction, aucun
 * nom ni identifiant ; la portée par installation de la personne s'applique.
 */
@RestController
public class FluxExtractionController {

    static final String RACINE = "/api/v1/analytique/flux";
    private static final Optional<String> CSV = Optional.of(FormatFichier.CSV.name());

    private final ContexteLocataire contexte;
    private final ContexteUtilisateur utilisateur;
    private final ExporterCasGestionnaire cas;
    private final ExporterResultatGestionnaire resultats;

    public FluxExtractionController(ContexteLocataire contexte, ContexteUtilisateur utilisateur, ExporterCasGestionnaire cas,
                                    ExporterResultatGestionnaire resultats) {
        this.contexte = contexte;
        this.utilisateur = utilisateur;
        this.cas = cas;
        this.resultats = resultats;
    }

    @GetMapping(RACINE + "/cas")
    public ResponseEntity<byte[]> cas(@ParameterObject @ModelAttribute FluxCasDemande demande) {
        return AnalytiqueMappeur.fichier(cas.traiter(new ExporterCasCommande(contexte.locataireId(), new DemandeExportCasVue(
                Optional.ofNullable(demande.programmeId()), Optional.ofNullable(demande.installationId()), Optional.ofNullable(demande.debut()),
                Optional.ofNullable(demande.fin()), CSV, false, Optional.empty()), utilisateur.acteur())));
    }

    @GetMapping(RACINE + "/indicateurs/{id}")
    public ResponseEntity<byte[]> indicateur(@PathVariable UUID id, @ParameterObject @ModelAttribute FluxIndicateurDemande demande) {
        CalculerIndicateurRequete calcul = new CalculerIndicateurRequete(contexte.locataireId(), id, Optional.ofNullable(demande.installationId()),
                Optional.ofNullable(demande.debut()), Optional.ofNullable(demande.fin()));
        return resultats.traiter(new ExporterResultatRequete(calcul, CSV)).map(AnalytiqueMappeur::fichier)
                .orElseThrow(IndicateurIntrouvable::new);
    }
}
