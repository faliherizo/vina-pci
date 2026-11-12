package ca.vinaitsolution.pci.audit.api.controller;

import ca.vinaitsolution.pci.audit.api.dto.EntreeJournalReponse;
import ca.vinaitsolution.pci.audit.api.dto.ExportJournalDemande;
import ca.vinaitsolution.pci.audit.api.dto.JournalDemande;
import ca.vinaitsolution.pci.audit.api.dto.VerificationChaineReponse;
import ca.vinaitsolution.pci.audit.api.dto.VersionJournalReponse;
import ca.vinaitsolution.pci.audit.api.mappeur.AuditMappeur;
import ca.vinaitsolution.pci.audit.application.commande.ExporterJournalCommande;
import ca.vinaitsolution.pci.audit.application.commande.gestionnaire.ExporterJournalGestionnaire;
import ca.vinaitsolution.pci.audit.application.critere.CriteresJournal;
import ca.vinaitsolution.pci.audit.application.requete.LireVersionsRequete;
import ca.vinaitsolution.pci.audit.application.requete.ListerJournalRequete;
import ca.vinaitsolution.pci.audit.application.requete.VerifierChaineRequete;
import ca.vinaitsolution.pci.audit.application.requete.gestionnaire.LireVersionsGestionnaire;
import ca.vinaitsolution.pci.audit.application.requete.gestionnaire.ListerJournalGestionnaire;
import ca.vinaitsolution.pci.audit.application.requete.gestionnaire.VerifierChaineGestionnaire;
import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

/** Journal de configuration du tenant (MT-05) : consultation filtrée, versions d'un objet, vérification de la chaîne, export. */
@RestController
@RequestMapping("/api/v1/audit/configuration")
public class JournalConfigurationController {

    /** Gestionnaires du journal. */
    public record Gestionnaires(ListerJournalGestionnaire liste, LireVersionsGestionnaire versions, VerifierChaineGestionnaire verification,
                                ExporterJournalGestionnaire export) {
    }

    private final ContexteLocataire contexte;
    private final Gestionnaires gestionnaires;

    public JournalConfigurationController(ContexteLocataire contexte, ListerJournalGestionnaire liste, LireVersionsGestionnaire versions,
                                          VerifierChaineGestionnaire verification) {
        this(contexte, new Gestionnaires(liste, versions, verification, null));
    }

    private JournalConfigurationController(ContexteLocataire contexte, Gestionnaires gestionnaires) {
        this.contexte = contexte;
        this.gestionnaires = gestionnaires;
    }
}
