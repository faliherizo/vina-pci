package ca.vinaitsolution.pci.soutien.application.validator;

import ca.vinaitsolution.pci.commun.application.validator.ErreursValidation;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.soutien.application.commande.SignalerBilletCommande;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Capture;
import ca.vinaitsolution.pci.soutien.domaine.valeur.CheminEcran;
import ca.vinaitsolution.pci.soutien.domaine.valeur.ContenuBillet;
import ca.vinaitsolution.pci.soutien.domaine.valeur.DescriptionBillet;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Priorite;
import ca.vinaitsolution.pci.soutien.domaine.valeur.TitreBillet;
import ca.vinaitsolution.pci.soutien.domaine.valeur.TypeCapture;

import java.util.Arrays;
import java.util.Optional;

/**
 * Valide un signalement (ST-68, CA-1) : toutes les erreurs rapportées ensemble, chacune sur son champ. Le consentement à l'envoi
 * est toujours exigé ; l'attestation « aucun renseignement de santé » l'est dès qu'une capture accompagne le billet (ADR 0060).
 */
public class SaisieBilletValidator {

    static final String CONSENTEMENT_REQUIS = "soutien.consentement-requis";
    static final String ATTESTATION_REQUISE = "soutien.attestation-capture-requise";
    static final String PRIORITE_INVALIDE = "soutien.priorite-invalide";
    static final String CAPTURE_INVALIDE = "soutien.capture-invalide";

    public SaisieValidee valider(SignalerBilletCommande.Saisie saisie) {
        ErreursValidation erreurs = new ErreursValidation();
        Optional<TitreBillet> titre = erreurs.champ(() -> new TitreBillet(saisie.titre()));
        Optional<DescriptionBillet> description = erreurs.champ(() -> new DescriptionBillet(saisie.description()));
        Optional<CheminEcran> ecran = erreurs.champ(() -> new CheminEcran(saisie.ecran()));
        Optional<Priorite> priorite = erreurs.champ(() -> priorite(saisie.priorite()));
        Optional<Optional<Capture>> capture = erreurs.champ(() -> saisie.capture().map(SaisieBilletValidator::capture));
        verifierConsentements(saisie, erreurs);
        erreurs.verifier();
        ContenuBillet contenu = new ContenuBillet(titre.orElseThrow(), description.orElseThrow(), ecran.orElseThrow(),
                capture.orElseThrow().isPresent());
        return new SaisieValidee(contenu, priorite.orElseThrow(), capture.orElseThrow());
    }

    /** Priorité P1 à P4 ; toute autre valeur est refusée sur le champ {@code priorite}. */
    public static Priorite priorite(String valeur) {
        return Arrays.stream(Priorite.values()).filter(priorite -> priorite.name().equals(valeur)).findFirst()
                .orElseThrow(() -> ValidationEchouee.surLeChamp("priorite", PRIORITE_INVALIDE));
    }

    private static Capture capture(SignalerBilletCommande.CaptureSaisie saisie) {
        TypeCapture type = TypeCapture.duMedia(saisie.media())
                .orElseThrow(() -> ValidationEchouee.surLeChamp("capture", CAPTURE_INVALIDE));
        return new Capture(saisie.octets(), type);
    }

    private static void verifierConsentements(SignalerBilletCommande.Saisie saisie, ErreursValidation erreurs) {
        if (!saisie.consentementEnvoi()) {
            erreurs.ajouter("consentementEnvoi", CONSENTEMENT_REQUIS);
        }
        if (saisie.capture().isPresent() && !saisie.attestationCapture()) {
            erreurs.ajouter("attestationCapture", ATTESTATION_REQUISE);
        }
    }
}
