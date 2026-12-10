package ca.vinaitsolution.pci.soutien.api.mappeur;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.soutien.api.dto.BilletReponse;
import ca.vinaitsolution.pci.soutien.api.dto.ConsultationCaptureReponse;
import ca.vinaitsolution.pci.soutien.api.dto.MessageReponse;
import ca.vinaitsolution.pci.soutien.api.dto.ResumeBilletReponse;
import ca.vinaitsolution.pci.soutien.api.dto.SignalementDemande;
import ca.vinaitsolution.pci.soutien.api.dto.SyntheseBilletsReponse;
import ca.vinaitsolution.pci.soutien.application.commande.SignalerBilletCommande;
import ca.vinaitsolution.pci.soutien.application.vue.BilletVue;
import ca.vinaitsolution.pci.soutien.application.vue.CaptureVue;
import ca.vinaitsolution.pci.soutien.application.vue.ResumeBilletVue;
import ca.vinaitsolution.pci.soutien.application.vue.SyntheseBilletsVue;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.Base64;
import java.util.Optional;

/** DTO ⇄ commandes et vues du soutien ; la capture arrive en Base64 et repart en octets, jamais mise en cache. */
public final class SoutienMappeur {

    static final String CAPTURE_INVALIDE = "soutien.capture-invalide";

    private SoutienMappeur() {
    }

    public static SignalerBilletCommande.Saisie saisie(SignalementDemande demande) {
        Optional<SignalerBilletCommande.CaptureSaisie> capture = Optional.ofNullable(demande.capture())
                .filter(contenu -> !contenu.isBlank())
                .map(contenu -> new SignalerBilletCommande.CaptureSaisie(decoder(contenu), demande.typeCapture()));
        return new SignalerBilletCommande.Saisie(demande.titre(), demande.description(), demande.priorite(), demande.ecran(),
                capture, demande.consentementEnvoi(), demande.attestationCapture());
    }

    public static PageReponse<ResumeBilletReponse> billets(Page<ResumeBilletVue> page) {
        return new PageReponse<>(page.elements().stream().map(SoutienMappeur::resume).toList(), page.page(), page.taille(),
                page.total(), page.totalPages());
    }

    public static BilletReponse billet(BilletVue vue) {
        ResumeBilletVue resume = vue.resume();
        BilletVue.EcheancesVue echeances = vue.echeances();
        return new BilletReponse(resume.id(), resume.titre(), resume.priorite(), resume.statut(), resume.creeLe(), resume.echeance(),
                resume.estEnRetard(), resume.locataireCode().orElse(null), vue.description(), vue.ecran(), vue.demandeur(),
                echeances.priseEnCharge(), echeances.resolution(), echeances.prisEnChargeLe().orElse(null),
                echeances.resoluLe().orElse(null), vue.aCapture(),
                vue.messages().stream().map(message -> new MessageReponse(message.auteur(), message.texte(), message.envoyeLe()))
                        .toList(),
                vue.consultationsCapture().stream().map(ConsultationCaptureReponse::new).toList());
    }

    public static SyntheseBilletsReponse synthese(SyntheseBilletsVue vue) {
        return new SyntheseBilletsReponse(vue.ouvertsParPriorite(), vue.enRetard());
    }

    /** L'image ne doit rester dans aucun cache, ni être interprétée autrement que comme image (ADR 0060). */
    public static ResponseEntity<byte[]> capture(CaptureVue capture) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).contentType(MediaType.parseMediaType(capture.media()))
                .header("X-Content-Type-Options", "nosniff").body(capture.octets());
    }

    private static ResumeBilletReponse resume(ResumeBilletVue vue) {
        return new ResumeBilletReponse(vue.id(), vue.titre(), vue.priorite(), vue.statut(), vue.creeLe(), vue.echeance(),
                vue.estEnRetard(), vue.locataireCode().orElse(null));
    }

    private static byte[] decoder(String contenu) {
        try {
            return Base64.getDecoder().decode(contenu);
        } catch (IllegalArgumentException exception) {
            throw ValidationEchouee.surLeChamp("capture", CAPTURE_INVALIDE);
        }
    }
}
