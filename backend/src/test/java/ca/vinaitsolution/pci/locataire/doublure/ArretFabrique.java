package ca.vinaitsolution.pci.locataire.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.domaine.entite.AvisArret;
import ca.vinaitsolution.pci.locataire.domaine.valeur.AvisArretId;
import ca.vinaitsolution.pci.locataire.domaine.valeur.CibleAvis;
import ca.vinaitsolution.pci.locataire.domaine.valeur.ContenuAvis;
import ca.vinaitsolution.pci.locataire.domaine.valeur.MessageAvis;
import ca.vinaitsolution.pci.locataire.domaine.valeur.PeriodeArret;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Avis d'arrêt d'essai (ST-41) : publié le 1er décembre 2026 à 12 h UTC, arrêt de deux heures le surlendemain à 2 h. */
public final class ArretFabrique {

    public static final Instant PUBLICATION = Instant.parse("2026-12-01T12:00:00Z");
    public static final Instant DEBUT = Instant.parse("2026-12-03T02:00:00Z");
    public static final Instant FIN = DEBUT.plus(Duration.ofHours(2));
    public static final MessageAvis MESSAGE = new MessageAvis("Mise à jour de la plateforme", "Platform update");

    private ArretFabrique() {
    }

    public static ContenuAvis pourTous() {
        return new ContenuAvis(new PeriodeArret(DEBUT, FIN), MESSAGE, CibleAvis.tous());
    }

    public static ContenuAvis pour(LocataireId... locataires) {
        return new ContenuAvis(new PeriodeArret(DEBUT, FIN), MESSAGE, CibleAvis.designes(List.of(locataires)));
    }

    public static AvisArret publie(ContenuAvis contenu) {
        return AvisArret.publier(new AvisArretId(UUID.randomUUID()), contenu, PUBLICATION);
    }

    /** Avis publié maintenant pour un arrêt dans {@code delai}, d'une durée d'une heure (tests sur l'horloge réelle). */
    public static ContenuAvis dans(Instant maintenant, Duration delai, CibleAvis cible) {
        Instant debut = maintenant.plus(delai);
        return new ContenuAvis(new PeriodeArret(debut, debut.plus(Duration.ofHours(1))), MESSAGE, cible);
    }
}
