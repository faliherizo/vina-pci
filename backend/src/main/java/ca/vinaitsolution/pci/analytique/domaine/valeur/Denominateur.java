package ca.vinaitsolution.pci.analytique.domaine.valeur;

import java.util.Objects;

/** Dénominateur d'un indicateur (ST-03 bis) : stratégies fermées du code ; le type d'exposition est une donnée du tenant. */
public sealed interface Denominateur permits Denominateur.PatientsJours, Denominateur.Exposition {

    String nom();

    /** Patients-jours de l'installation sur la période. */
    record PatientsJours() implements Denominateur {

        @Override
        public String nom() {
            return "PATIENTS_JOURS";
        }
    }

    /** Jours-exposition ou nombre d'expositions d'un type, selon le mode du tenant. */
    record Exposition(ValeurRef type) implements Denominateur {

        public Exposition {
            Objects.requireNonNull(type, "type");
        }

        @Override
        public String nom() {
            return "EXPOSITION";
        }
    }
}
