package ca.vinaitsolution.pci.eclosion.application.vue;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Éclosion lue dans le fichier d'un système source (ST-50) : numéro du système maison, codes des installations dans la plateforme,
 * codes de la catégorie, de l'agent et des mesures tels que le système source les écrit (traduits par les correspondances du
 * référentiel, MT-04), période et sujet du pilote qui signe la reprise. Types neutres seulement (règle 5).
 */
public record EclosionReprisVue(String numero, Source source, Periode periode, String pilote) {

    public EclosionReprisVue {
        Objects.requireNonNull(numero, "numero");
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(periode, "periode");
        Objects.requireNonNull(pilote, "pilote");
    }

    /** Système source des codes, codes des installations, de la catégorie, de l'agent (facultatif) et des mesures. */
    public record Source(String systeme, List<String> installations, String categorie, Optional<String> agent, List<String> mesures) {

        public Source {
            Objects.requireNonNull(systeme, "systeme");
            installations = List.copyOf(installations);
            Objects.requireNonNull(categorie, "categorie");
            Objects.requireNonNull(agent, "agent");
            mesures = List.copyOf(mesures);
        }
    }

    /** Début et clôture éventuelle (vide : éclosion encore ouverte). */
    public record Periode(LocalDate debut, Optional<LocalDate> cloture) {

        public Periode {
            Objects.requireNonNull(debut, "debut");
            Objects.requireNonNull(cloture, "cloture");
        }
    }
}
