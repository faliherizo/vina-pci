package ca.vinaitsolution.pci.soutien.domaine.service;

import ca.vinaitsolution.pci.soutien.domaine.valeur.Delai;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Echeances;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Priorite;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Objects;

/**
 * Échéances de l'annexe 5 à partir de la création du billet : heures d'horloge, ou jours ouvrables (lundi à vendredi, dans le
 * fuseau du soutien) à la même heure. Les jours fériés ne sont pas déduits (hors périmètre de ST-68, à préciser avec le client).
 */
public final class CalculEcheances {

    private final ZoneId fuseau;

    public CalculEcheances(ZoneId fuseau) {
        this.fuseau = Objects.requireNonNull(fuseau, "fuseau");
    }

    public Echeances calculer(Priorite priorite, Instant depuis) {
        return new Echeances(ajouter(depuis, priorite.priseEnCharge()), ajouter(depuis, priorite.resolution()));
    }

    private Instant ajouter(Instant depuis, Delai delai) {
        if (delai.unite() == Delai.Unite.HEURES) {
            return depuis.plus(Duration.ofHours(delai.quantite()));
        }
        ZonedDateTime moment = depuis.atZone(fuseau);
        int restants = delai.quantite();
        while (restants > 0) {
            moment = moment.plusDays(1);
            if (estOuvrable(moment.getDayOfWeek())) {
                restants--;
            }
        }
        return moment.toInstant();
    }

    private static boolean estOuvrable(DayOfWeek jour) {
        return jour != DayOfWeek.SATURDAY && jour != DayOfWeek.SUNDAY;
    }
}
