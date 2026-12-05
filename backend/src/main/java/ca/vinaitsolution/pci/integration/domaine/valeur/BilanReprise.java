package ca.vinaitsolution.pci.integration.domaine.valeur;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Rapport d'une reprise (ST-47, CA-5) : volumes, et chaque ligne rejetée par son numéro et le code de son motif — jamais une valeur
 * du fichier.
 */
public record BilanReprise(VolumesReprise volumes, List<LigneRejetee> rejets) {

    /** Ligne rejetée : numéro dans le fichier (en-tête = 1) et code stable du motif. */
    public record LigneRejetee(int ligne, String cause) {

        public LigneRejetee {
            Objects.requireNonNull(cause, "cause");
        }
    }

    public BilanReprise {
        Objects.requireNonNull(volumes, "volumes");
        rejets = rejets.stream().sorted(Comparator.comparingInt(LigneRejetee::ligne)).toList();
        if (volumes.rejetees() != rejets.size()) {
            throw new IllegalArgumentException("Volume de rejets différent du nombre de lignes rejetées");
        }
    }

    /** Bilan des issues de chaque ligne. */
    public static BilanReprise de(List<IssueLigneReprise> issues) {
        List<LigneRejetee> rejets = issues.stream().filter(issue -> issue.sort() == IssueLigneReprise.Sort.REJETEE)
                .map(issue -> new LigneRejetee(issue.ligne(), issue.cause().orElseThrow())).toList();
        return new BilanReprise(new VolumesReprise(nombre(issues, IssueLigneReprise.Sort.REPRISE),
                nombre(issues, IssueLigneReprise.Sort.HORS_PROFONDEUR), nombre(issues, IssueLigneReprise.Sort.DOUBLON), rejets.size()), rejets);
    }

    private static int nombre(List<IssueLigneReprise> issues, IssueLigneReprise.Sort sort) {
        return (int) issues.stream().filter(issue -> issue.sort() == sort).count();
    }
}
