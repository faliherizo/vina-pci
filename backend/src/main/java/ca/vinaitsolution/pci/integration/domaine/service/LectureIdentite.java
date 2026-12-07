package ca.vinaitsolution.pci.integration.domaine.service;

import ca.vinaitsolution.pci.integration.domaine.valeur.ChampRepris;
import ca.vinaitsolution.pci.integration.domaine.valeur.IdentiteReprise;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Lecture de l'identification facultative d'un usager dans une ligne de reprise (ST-53) : aucune des trois données (nom, prénom,
 * naissance) → absente ; une ou deux → identité incomplète ; les trois → identité lue. La date de naissance suit le format des dates
 * du fichier, ou à défaut le format ISO (AAAA-MM-JJ) : un format qui porte l'heure (précautions) n'impose pas d'heure à une naissance.
 */
public final class LectureIdentite {

    static final String IDENTITE_INCOMPLETE = "integration.reprise.identite-incomplete";

    private LectureIdentite() {
    }

    /** Issue de la lecture : identité éventuelle, ou défaut de la ligne. */
    public record Issue(Optional<IdentiteReprise> identite, Optional<String> defaut) {

        public Issue {
            Objects.requireNonNull(identite, "identite");
            Objects.requireNonNull(defaut, "defaut");
        }

        static Issue absente() {
            return new Issue(Optional.empty(), Optional.empty());
        }

        static Issue refusee(String motif) {
            return new Issue(Optional.empty(), Optional.of(motif));
        }
    }

    /** Données d'identification d'une nature : nom, prénom et naissance. */
    public record Champs<C extends Enum<C> & ChampRepris>(C nom, C prenom, C naissance) {
    }

    public static <C extends Enum<C> & ChampRepris> Issue lire(LectureReprise.Ligne<C> ligne, Champs<C> champs, DateTimeFormatter format) {
        List<Optional<String>> valeurs = List.of(ligne.valeur(champs.nom()), ligne.valeur(champs.prenom()), ligne.valeur(champs.naissance()));
        long presentes = valeurs.stream().filter(Optional::isPresent).count();
        if (presentes == 0) {
            return Issue.absente();
        }
        if (presentes < valeurs.size()) {
            return Issue.refusee(IDENTITE_INCOMPLETE);
        }
        return jour(valeurs.get(2).orElseThrow(), format)
                .map(naissance -> new Issue(Optional.of(new IdentiteReprise(valeurs.get(0).orElseThrow(), valeurs.get(1).orElseThrow(),
                        naissance)), Optional.empty()))
                .orElseGet(() -> Issue.refusee(ConversionCsvAdt.DATE_ILLISIBLE));
    }

    /** Jour au format des dates du fichier, ou à défaut au format ISO (AAAA-MM-JJ) ; vide si illisible. */
    static Optional<LocalDate> jour(String texte, DateTimeFormatter format) {
        return date(texte, format).or(() -> date(texte, DateTimeFormatter.ISO_LOCAL_DATE));
    }

    private static Optional<LocalDate> date(String texte, DateTimeFormatter format) {
        try {
            return Optional.of(LocalDate.parse(texte, format));
        } catch (DateTimeException illisible) {
            return Optional.empty();
        }
    }
}
