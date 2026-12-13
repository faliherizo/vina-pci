package ca.vinaitsolution.pci.analytique.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Mode de comparaison de courbes épidémiques (ST-35, réponse C-67) : chaque mode planifie les séries à tracer à partir de la période
 * et des installations demandées ; un nouveau mode s'ajoute par une constante, sans condition à modifier ailleurs.
 */
public enum ModeComparaison {

    /** La courbe demandée et la même courbe un an plus tôt (R-1 à R-3) : au plus une installation, aucune pour toute la portée. */
    ANNEE_PRECEDENTE {
        @Override
        public List<SerieComparee> planifier(Periode periode, List<UUID> installations) {
            if (installations.stream().distinct().count() > 1) {
                throw ValidationEchouee.surLeChamp(CHAMP_INSTALLATION, INSTALLATION_UNIQUE);
            }
            Optional<UUID> installation = installations.stream().findFirst();
            return List.of(new SerieComparee(installation, periode), new SerieComparee(installation, periode.anneePrecedente()));
        }
    },

    /** Une courbe par installation distincte, dans l'ordre de la demande, sur la même période (R-4). */
    INSTALLATIONS {
        @Override
        public List<SerieComparee> planifier(Periode periode, List<UUID> installations) {
            List<UUID> distinctes = installations.stream().distinct().toList();
            if (distinctes.size() < INSTALLATIONS_MINIMUM || distinctes.size() > INSTALLATIONS_MAXIMUM) {
                throw ValidationEchouee.surLeChamp(CHAMP_INSTALLATION, INSTALLATIONS_NOMBRE);
            }
            return distinctes.stream().map(installation -> new SerieComparee(Optional.of(installation), periode)).toList();
        }
    };

    /**
     * Borne de ressource (OWASP API4), non fonctionnelle : au-delà des hôpitaux de toute région (réponse E-133, ST-72). La lisibilité
     * au-delà de six courbes relève de l'affichage (petits multiples), pas d'un refus.
     */
    public static final int INSTALLATIONS_MAXIMUM = 50;
    public static final int INSTALLATIONS_MINIMUM = 2;
    static final String CHAMP_INSTALLATION = "installationId";
    static final String INSTALLATION_UNIQUE = "analytique.comparaison.installation-unique";
    static final String INSTALLATIONS_NOMBRE = "analytique.comparaison.installations-nombre";

    /** Séries à tracer, dans l'ordre d'affichage ; refus par champ (400) si les installations ne conviennent pas au mode. */
    public abstract List<SerieComparee> planifier(Periode periode, List<UUID> installations);

    public static Optional<ModeComparaison> parNom(String nom) {
        return Arrays.stream(values()).filter(mode -> mode.name().equals(nom)).findFirst();
    }
}
