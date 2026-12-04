package ca.vinaitsolution.pci.locataire.application.validator;

import ca.vinaitsolution.pci.commun.application.validator.ErreursValidation;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.application.commande.PublierAvisArretCommande;
import ca.vinaitsolution.pci.locataire.domaine.port.LocataireRepository;
import ca.vinaitsolution.pci.locataire.domaine.valeur.CibleAvis;
import ca.vinaitsolution.pci.locataire.domaine.valeur.ContenuAvis;
import ca.vinaitsolution.pci.locataire.domaine.valeur.MessageAvis;
import ca.vinaitsolution.pci.locataire.domaine.valeur.PeriodeArret;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Valide un avis d'arrêt saisi (ST-41, règles 2 à 4) : toutes les erreurs rapportées ensemble, chacune sur son champ. Un tenant
 * désigné doit être inscrit au registre.
 */
public class AvisArretValidator {

    static final String LOCATAIRE_INCONNU = "locataire.arret.locataire-inconnu";

    private final LocataireRepository locataires;

    public AvisArretValidator(LocataireRepository locataires) {
        this.locataires = locataires;
    }

    public ContenuAvis valider(PublierAvisArretCommande commande) {
        ErreursValidation erreurs = new ErreursValidation();
        Optional<PeriodeArret> periode = erreurs.champ(() -> new PeriodeArret(commande.debut(), commande.fin()));
        Optional<MessageAvis> message = erreurs.champ(() -> new MessageAvis(commande.messageFr(), commande.messageEn()));
        Optional<CibleAvis> cible = erreurs.champ(() -> cible(commande));
        if (cible.filter(this::designeUnTenantInconnu).isPresent()) {
            erreurs.ajouter("locataires", LOCATAIRE_INCONNU);
        }
        erreurs.verifier();
        return new ContenuAvis(periode.orElseThrow(), message.orElseThrow(), cible.orElseThrow());
    }

    private static CibleAvis cible(PublierAvisArretCommande commande) {
        if (commande.estTousLesLocataires()) {
            return CibleAvis.tous();
        }
        List<LocataireId> designes = Optional.ofNullable(commande.locataires()).orElse(List.of()).stream().filter(Objects::nonNull)
                .map(LocataireId::new).toList();
        return CibleAvis.designes(designes);
    }

    private boolean designeUnTenantInconnu(CibleAvis cible) {
        return cible.locataires().stream().anyMatch(locataire -> locataires.charger(locataire).isEmpty());
    }
}
