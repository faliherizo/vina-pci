package ca.vinaitsolution.pci.surveillance.application.vue;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Cas lu dans le fichier d'un système source (ST-49) : patient déjà rapproché, code de l'installation dans la plateforme, codes du
 * programme et de l'état tels que le système source les écrit (traduits par les correspondances du référentiel, MT-04), date de
 * début et sujet du pilote qui signe la reprise.
 */
public record CasReprisVue(UUID patient, Source source, LocalDate debut, String pilote) {

    public CasReprisVue {
        Objects.requireNonNull(patient, "patient");
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(debut, "debut");
        Objects.requireNonNull(pilote, "pilote");
    }

    /** Système source des codes, code de l'installation, codes du programme et de l'état dans ce système. */
    public record Source(String systeme, String installation, String programme, String etat) {

        public Source {
            Objects.requireNonNull(systeme, "systeme");
            Objects.requireNonNull(installation, "installation");
            Objects.requireNonNull(programme, "programme");
            Objects.requireNonNull(etat, "etat");
        }
    }
}
