package ca.vinaitsolution.pci.surveillance.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

import java.time.Duration;
import java.util.Collections;
import java.util.Set;

/** Critère déclaratif d'une définition : un type fermé du code, des paramètres du tenant (ST-03, règles 1 et 6). */
public sealed interface Critere permits Critere.Organisme, Critere.Specimen, Critere.DelaiAdmission, Critere.Exposition {

    int VALEURS_MAXIMALES = 50;
    int HEURES_MAXIMALES = 8760;
    String VALEURS_INVALIDES = "surveillance.critere.valeurs-invalides";
    String DELAI_INVALIDE = "surveillance.critere.delai-invalide";

    TypeCritere type();

    boolean estSatisfait(FaitsResultat faits);

    /** Au moins un des organismes listés a été identifié. */
    record Organisme(Set<ValeurRef> organismes) implements Critere {

        public Organisme {
            organismes = exigerValeurs(organismes);
        }

        @Override
        public TypeCritere type() {
            return TypeCritere.ORGANISME;
        }

        @Override
        public boolean estSatisfait(FaitsResultat faits) {
            return !Collections.disjoint(organismes, faits.organismes());
        }
    }

    /** Le spécimen est d'un des types listés. */
    record Specimen(Set<ValeurRef> specimens) implements Critere {

        public Specimen {
            specimens = exigerValeurs(specimens);
        }

        @Override
        public TypeCritere type() {
            return TypeCritere.SPECIMEN;
        }

        @Override
        public boolean estSatisfait(FaitsResultat faits) {
            return specimens.contains(faits.specimen());
        }
    }

    /** Prélèvement au moins tant d'heures après l'admission du séjour (attribution nosocomiale) ; sans séjour, non satisfait. */
    record DelaiAdmission(int heuresMinimum) implements Critere {

        public DelaiAdmission {
            if (heuresMinimum < 0 || heuresMinimum > HEURES_MAXIMALES) {
                throw ValidationEchouee.surLeChamp("criteres", DELAI_INVALIDE);
            }
        }

        @Override
        public TypeCritere type() {
            return TypeCritere.DELAI_ADMISSION;
        }

        @Override
        public boolean estSatisfait(FaitsResultat faits) {
            return faits.admisLe().filter(admission -> Duration.between(admission, faits.preleveLe()).toHours() >= heuresMinimum)
                    .isPresent();
        }
    }

    /**
     * Exposition du patient (ST-03 bis, règle 5) : un type admis, commencé au moins {@code heuresMinimum} avant le prélèvement, en
     * place au prélèvement ou retiré depuis au plus {@code heuresDepuisRetrait}.
     */
    record Exposition(Set<ValeurRef> types, int heuresMinimum, int heuresDepuisRetrait) implements Critere {

        public Exposition {
            types = exigerValeurs(types);
            if (heuresMinimum < 0 || heuresMinimum > HEURES_MAXIMALES || heuresDepuisRetrait < 0
                    || heuresDepuisRetrait > HEURES_MAXIMALES) {
                throw ValidationEchouee.surLeChamp("criteres", DELAI_INVALIDE);
            }
        }

        @Override
        public TypeCritere type() {
            return TypeCritere.EXPOSITION;
        }

        @Override
        public boolean estSatisfait(FaitsResultat faits) {
            return faits.expositions().stream().anyMatch(exposition -> types.contains(exposition.type())
                    && !exposition.debut().plusHours(heuresMinimum).isAfter(faits.preleveLe())
                    && exposition.fin().map(fin -> !fin.plusHours(heuresDepuisRetrait).isBefore(faits.preleveLe())).orElse(true));
        }
    }

    private static Set<ValeurRef> exigerValeurs(Set<ValeurRef> valeurs) {
        if (valeurs.isEmpty() || valeurs.size() > VALEURS_MAXIMALES) {
            throw ValidationEchouee.surLeChamp("criteres", VALEURS_INVALIDES);
        }
        return Set.copyOf(valeurs);
    }
}
