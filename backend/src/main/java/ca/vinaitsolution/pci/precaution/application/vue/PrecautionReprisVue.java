package ca.vinaitsolution.pci.precaution.application.vue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Précaution lue dans le fichier d'un système source (ST-48) : patient déjà rapproché, code de l'installation dans la plateforme,
 * codes du type, du motif et du motif de levée tels que le système source les écrit, traduits par les correspondances du
 * référentiel (MT-04).
 */
public record PrecautionReprisVue(UUID patient, Source source, LocalDateTime debut, Optional<Levee> levee, Origine origine) {

    /** Précaution reprise sans notes ni prélèvement d'origine. */
    public PrecautionReprisVue(UUID patient, Source source, LocalDateTime debut, Optional<Levee> levee) {
        this(patient, source, debut, levee, Origine.AUCUNE);
    }

    public PrecautionReprisVue {
        Objects.requireNonNull(patient, "patient");
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(debut, "debut");
        Objects.requireNonNull(levee, "levee");
        Objects.requireNonNull(origine, "origine");
    }

    /**
     * Notes complémentaires et prélèvement d'origine (date, résultat) tels que les écrit le système source (ST-54) ; types neutres.
     * Aucune valeur dans un {@code toString()}.
     */
    public record Origine(Optional<String> notes, Optional<LocalDate> prelevementLe, Optional<String> resultat) {

        public static final Origine AUCUNE = new Origine(Optional.empty(), Optional.empty(), Optional.empty());

        public Origine {
            Objects.requireNonNull(notes, "notes");
            Objects.requireNonNull(prelevementLe, "prelevementLe");
            Objects.requireNonNull(resultat, "resultat");
        }

        @Override
        public String toString() {
            return "Origine[***]";
        }
    }

    /** Système source des codes, code de l'installation, codes du type et du motif dans ce système. */
    public record Source(String systeme, String installation, String type, String motif) {

        public Source {
            Objects.requireNonNull(systeme, "systeme");
            Objects.requireNonNull(installation, "installation");
            Objects.requireNonNull(type, "type");
            Objects.requireNonNull(motif, "motif");
        }
    }

    /** Fin de la précaution et code du motif de levée dans le système source. */
    public record Levee(LocalDateTime fin, String motif) {

        public Levee {
            Objects.requireNonNull(fin, "fin");
            Objects.requireNonNull(motif, "motif");
        }
    }
}
