package ca.vinaitsolution.pci.integration.domaine.service;

import ca.vinaitsolution.pci.integration.domaine.valeur.ChampRepris;
import ca.vinaitsolution.pci.integration.domaine.valeur.OrigineReprise;

import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.Optional;

/**
 * Lecture de l'origine facultative d'un portage ou d'une précaution repris (ST-54) : notes complémentaires (sauts de ligne et
 * tabulations admis, aucun autre caractère de contrôle) et prélèvement d'origine, dont la date et le résultat vont ensemble. La date
 * suit le format des dates du fichier, ou à défaut le format ISO.
 */
public final class LectureOrigine {

    static final String NOTES_INVALIDES = "integration.reprise.notes-invalides";
    static final String PRELEVEMENT_INCOMPLET = "integration.reprise.prelevement-incomplet";

    /** Sauts de ligne (Unix ou Windows) et tabulation : seuls caractères de contrôle admis dans des notes. */
    private static final String CONTROLES_ADMIS = "\n\r\t";

    private LectureOrigine() {
    }

    /** Issue de la lecture : origine, ou défaut de la ligne. */
    public record Issue(OrigineReprise origine, Optional<String> defaut) {

        public Issue {
            Objects.requireNonNull(origine, "origine");
            Objects.requireNonNull(defaut, "defaut");
        }

        static Issue refusee(String motif) {
            return new Issue(OrigineReprise.AUCUNE, Optional.of(motif));
        }
    }

    /** Données d'origine d'une nature : notes, date et résultat du prélèvement. */
    public record Champs<C extends Enum<C> & ChampRepris>(C notes, C prelevement, C resultat) {
    }

    public static <C extends Enum<C> & ChampRepris> Issue lire(LectureReprise.Ligne<C> ligne, Champs<C> champs, DateTimeFormatter format) {
        Optional<String> notes = ligne.valeur(champs.notes());
        if (notes.filter(LectureOrigine::porteUnControleInterdit).isPresent()) {
            return Issue.refusee(NOTES_INVALIDES);
        }
        Optional<String> le = ligne.valeur(champs.prelevement());
        Optional<String> resultat = ligne.valeur(champs.resultat());
        if (le.isPresent() != resultat.isPresent()) {
            return Issue.refusee(PRELEVEMENT_INCOMPLET);
        }
        if (le.isEmpty()) {
            return new Issue(new OrigineReprise(notes, Optional.empty()), Optional.empty());
        }
        return LectureIdentite.jour(le.get(), format)
                .map(jour -> new Issue(new OrigineReprise(notes, Optional.of(new OrigineReprise.Prelevement(jour, resultat.orElseThrow()))),
                        Optional.empty()))
                .orElseGet(() -> Issue.refusee(ConversionCsvAdt.DATE_ILLISIBLE));
    }

    private static boolean porteUnControleInterdit(String texte) {
        return texte.chars().anyMatch(caractere -> Character.isISOControl(caractere) && CONTROLES_ADMIS.indexOf(caractere) < 0);
    }
}
