package ca.vinaitsolution.pci.locataire.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.domaine.exception.AvisArretDejaRetire;
import ca.vinaitsolution.pci.locataire.domaine.exception.PreavisArretInsuffisant;
import ca.vinaitsolution.pci.locataire.domaine.valeur.AvisArretId;
import ca.vinaitsolution.pci.locataire.domaine.valeur.ContenuAvis;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * Avis d'arrêt planifié publié par l'éditeur (ST-41) : affiché aux tenants visés de sa publication jusqu'à la fin de l'arrêt, sauf
 * retrait. Son contenu ne change pas : pour le corriger, on le retire et on en publie un autre, sous le même préavis.
 */
public final class AvisArret {

    /** Préavis contractuel du gabarit SQ-EXI02, X-7.6 : bandeau sur le site au moins 24 h avant tout arrêt. */
    public static final Duration PREAVIS_MINIMAL = Duration.ofHours(24);

    private final AvisArretId id;
    private final ContenuAvis contenu;
    private final Instant publieLe;
    private Instant retireLe;

    private AvisArret(AvisArretId id, ContenuAvis contenu, Instant publieLe, Instant retireLe) {
        this.id = Objects.requireNonNull(id, "id");
        this.contenu = Objects.requireNonNull(contenu, "contenu");
        this.publieLe = Objects.requireNonNull(publieLe, "publieLe");
        this.retireLe = retireLe;
    }

    /** @throws PreavisArretInsuffisant si l'arrêt commence moins de 24 heures après la publication */
    public static AvisArret publier(AvisArretId id, ContenuAvis contenu, Instant maintenant) {
        if (contenu.periode().debut().isBefore(maintenant.plus(PREAVIS_MINIMAL))) {
            throw new PreavisArretInsuffisant();
        }
        return new AvisArret(id, contenu, maintenant, null);
    }

    /** Avis relu tel qu'enregistré : la règle de préavis, vérifiée à la publication, ne s'y applique plus. */
    public static AvisArret reconstituer(AvisArretId id, ContenuAvis contenu, Instant publieLe, Optional<Instant> retireLe) {
        return new AvisArret(id, contenu, publieLe, retireLe.orElse(null));
    }

    /** @throws AvisArretDejaRetire si l'avis est déjà retiré */
    public void retirer(Instant maintenant) {
        if (retireLe != null) {
            throw new AvisArretDejaRetire();
        }
        retireLe = Objects.requireNonNull(maintenant, "maintenant");
    }

    /** Vrai si le bandeau s'affiche pour ce tenant à ce moment : publié, non retiré, arrêt non terminé, tenant visé. */
    public boolean estEnVigueurPour(LocataireId locataire, Instant moment) {
        return retireLe == null && contenu.cible().vise(locataire) && !moment.isBefore(publieLe)
                && moment.isBefore(contenu.periode().fin());
    }

    public AvisArretId id() {
        return id;
    }

    public ContenuAvis contenu() {
        return contenu;
    }

    public Instant publieLe() {
        return publieLe;
    }

    public Optional<Instant> retireLe() {
        return Optional.ofNullable(retireLe);
    }
}
