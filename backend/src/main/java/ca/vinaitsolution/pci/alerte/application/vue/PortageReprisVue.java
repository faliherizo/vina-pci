package ca.vinaitsolution.pci.alerte.application.vue;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Portage lu dans le fichier d'un système source (ST-47) : patient déjà rapproché, codes de l'agent et du motif de fin
 * tels que le système source les écrit, traduits par les correspondances du référentiel (MT-04), et auteur de la reprise.
 */
public record PortageReprisVue(UUID patient, Source source, LocalDate debut, Optional<Levee> levee, Acteur auteur) {

    public PortageReprisVue {
        Objects.requireNonNull(patient, "patient");
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(debut, "debut");
        Objects.requireNonNull(levee, "levee");
        Objects.requireNonNull(auteur, "auteur");
    }

    /** Système source des codes et code de l'agent dans ce système. */
    public record Source(String systeme, String agent) {

        public Source {
            Objects.requireNonNull(systeme, "systeme");
            Objects.requireNonNull(agent, "agent");
        }
    }

    /** Fin du portage et code du motif de fin dans le système source. */
    public record Levee(LocalDate fin, String motif) {

        public Levee {
            Objects.requireNonNull(fin, "fin");
            Objects.requireNonNull(motif, "motif");
        }
    }
}
