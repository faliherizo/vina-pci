package ca.vinaitsolution.pci.integration.api.mappeur;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.integration.api.dto.DescriptionRepriseDemande;
import ca.vinaitsolution.pci.integration.api.dto.LigneRejeteeReponse;
import ca.vinaitsolution.pci.integration.api.dto.RepriseDemande;
import ca.vinaitsolution.pci.integration.api.dto.RepriseReponse;
import ca.vinaitsolution.pci.integration.application.vue.LigneRejeteeVue;
import ca.vinaitsolution.pci.integration.application.vue.RepriseVue;
import ca.vinaitsolution.pci.integration.application.vue.SaisieRepriseVue;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

/** DTO ↔ vues des reprises du système maison (ST-47 à ST-50). */
public final class RepriseApiMappeur {

    public static final String GABARIT_PORTAGES = "gabarit-reprise-portages.csv";
    public static final String GABARIT_PRECAUTIONS = "gabarit-reprise-precautions.csv";
    public static final String GABARIT_CAS = "gabarit-reprise-cas.csv";
    public static final String GABARIT_ECLOSIONS = "gabarit-reprise-eclosions.csv";
    private static final MediaType CSV = new MediaType("text", "csv", StandardCharsets.UTF_8);

    private RepriseApiMappeur() {
    }

    public static SaisieRepriseVue saisie(RepriseDemande demande) {
        return new SaisieRepriseVue(demande.typeIdentifiant(), demande.systemeSource(), Optional.ofNullable(demande.description())
                .map(RepriseApiMappeur::description), new SaisieRepriseVue.Portee(Optional.ofNullable(demande.depuis()),
                Optional.ofNullable(demande.agents()).orElse(List.of())));
    }

    /** Contenu du fichier ; absent, un texte vide que la lecture refuse comme fichier vide. */
    public static String contenu(RepriseDemande demande) {
        return Optional.ofNullable(demande.contenu()).orElse("");
    }

    public static RepriseReponse reprise(RepriseVue vue) {
        RepriseVue.Volumes volumes = vue.volumes();
        return new RepriseReponse(vue.id(), vue.nature(), vue.chargeLe(), vue.portee().depuis().orElse(null), vue.portee().agents(),
                volumes.lues(), volumes.reprises(), volumes.horsProfondeur(), volumes.doublons(), volumes.rejetees(), vue.tauxRejet());
    }

    public static PageReponse<RepriseReponse> reprises(Page<RepriseVue> page) {
        return new PageReponse<>(page.elements().stream().map(RepriseApiMappeur::reprise).toList(), page.page(), page.taille(), page.total(),
                page.totalPages());
    }

    public static PageReponse<LigneRejeteeReponse> rejets(Page<LigneRejeteeVue> page) {
        return new PageReponse<>(page.elements().stream().map(rejet -> new LigneRejeteeReponse(rejet.ligne(), rejet.code())).toList(),
                page.page(), page.taille(), page.total(), page.totalPages());
    }

    /** Gabarit en pièce jointe CSV (UTF-8), sous le nom de fichier de sa nature. */
    public static ResponseEntity<byte[]> gabarit(String contenu, String nom) {
        return ResponseEntity.ok().contentType(CSV).header(HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.attachment().filename(nom, StandardCharsets.UTF_8).build().toString())
                .body(contenu.getBytes(StandardCharsets.UTF_8));
    }

    private static SaisieRepriseVue.Description description(DescriptionRepriseDemande demande) {
        return new SaisieRepriseVue.Description(demande.separateur(), demande.colonnes(), demande.formatDate());
    }
}
