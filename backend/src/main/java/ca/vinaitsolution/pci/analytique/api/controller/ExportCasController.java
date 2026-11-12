package ca.vinaitsolution.pci.analytique.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.analytique.api.dto.ExportCasDemande;
import ca.vinaitsolution.pci.analytique.api.mappeur.AnalytiqueMappeur;
import ca.vinaitsolution.pci.analytique.application.commande.ExporterCasCommande;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.ExporterCasGestionnaire;
import ca.vinaitsolution.pci.analytique.application.vue.DemandeExportCasVue;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

/** Export de la liste des cas (ST-08, CA-2, CA-3) : dé-identifié sauf permission et motif ; journalisé s'il est nominatif. */
@RestController
public class ExportCasController {

    private final ContexteLocataire contexte;
    private final ContexteUtilisateur utilisateur;
    private final ExporterCasGestionnaire export;

    public ExportCasController(ContexteLocataire contexte, ContexteUtilisateur utilisateur, ExporterCasGestionnaire export) {
        this.contexte = contexte;
        this.utilisateur = utilisateur;
        this.export = export;
    }

    @PostMapping("/api/v1/analytique/exports/cas")
    public ResponseEntity<byte[]> exporter(@RequestBody ExportCasDemande demande) {
        return AnalytiqueMappeur.fichier(export.traiter(new ExporterCasCommande(contexte.locataireId(), new DemandeExportCasVue(
                Optional.ofNullable(demande.programmeId()), Optional.ofNullable(demande.installationId()), Optional.ofNullable(demande.debut()),
                Optional.ofNullable(demande.fin()), Optional.ofNullable(demande.format()), Boolean.TRUE.equals(demande.nominatif()),
                Optional.ofNullable(demande.motif())), utilisateur.acteur())));
    }
}
