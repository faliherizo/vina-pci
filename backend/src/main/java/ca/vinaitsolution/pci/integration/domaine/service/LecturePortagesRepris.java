package ca.vinaitsolution.pci.integration.domaine.service;

import ca.vinaitsolution.pci.integration.domaine.valeur.ChampPortageRepris;
import ca.vinaitsolution.pci.integration.domaine.valeur.DescriptionReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.LignePortageRepris;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Lit un fichier de reprise des portages décrit par le pilote ou au gabarit (ST-47, ADR 0050), sur la lecture commune
 * {@link LectureReprise} (bornes du fichier, valeur obligatoire vide, valeur trop longue). Une ligne est ensuite refusée pour son
 * premier défaut (date illisible, levée incomplète, fin antérieure au début) ; un portage levé avant la profondeur reprise (2 ans,
 * hypothèse Q-105) est hors profondeur.
 */
public final class LecturePortagesRepris {

    public static final int MAXIMUM = LectureReprise.MAXIMUM;
    public static final int CARACTERES_MAXIMUM = LectureReprise.CARACTERES_MAXIMUM;
    public static final Period PROFONDEUR = LectureReprise.PROFONDEUR;

    private LecturePortagesRepris() {
    }

    public static List<LignePortageRepris> lire(String contenu, DescriptionReprise<ChampPortageRepris> description, LocalDate aujourdhui) {
        Lecteur lecteur = new Lecteur(description.donnees(), description.formatDates(), aujourdhui.minus(PROFONDEUR));
        return LectureReprise.lire(contenu, description).stream().map(lecteur::lire).toList();
    }

    /** Lecture d'une ligne selon le format des dates et la limite de profondeur. */
    private record Lecteur(List<ChampPortageRepris> donnees, DateTimeFormatter format, LocalDate limite) {

        LignePortageRepris lire(LectureReprise.Ligne<ChampPortageRepris> ligne) {
            Optional<String> defaut = ligne.defaut(donnees);
            if (defaut.isPresent()) {
                return new LignePortageRepris.Refusee(ligne.numero(), defaut.get());
            }
            Optional<LocalDate> debut = date(ligne.valeur(ChampPortageRepris.DEBUT));
            Optional<String> finLue = ligne.valeur(ChampPortageRepris.FIN);
            Optional<LocalDate> fin = finLue.flatMap(texte -> date(Optional.of(texte)));
            if (debut.isEmpty() || finLue.isPresent() && fin.isEmpty()) {
                return new LignePortageRepris.Refusee(ligne.numero(), ConversionCsvAdt.DATE_ILLISIBLE);
            }
            Optional<String> motif = ligne.valeur(ChampPortageRepris.MOTIF_FIN);
            if (fin.isPresent() != motif.isPresent()) {
                return new LignePortageRepris.Refusee(ligne.numero(), LectureReprise.LEVEE_INCOMPLETE);
            }
            return levee(ligne, debut.get(), fin.map(jour -> new LignePortageRepris.Levee(jour, motif.orElseThrow())));
        }

        private LignePortageRepris levee(LectureReprise.Ligne<ChampPortageRepris> ligne, LocalDate debut,
                                         Optional<LignePortageRepris.Levee> levee) {
            if (levee.filter(fin -> fin.fin().isBefore(debut)).isPresent()) {
                return new LignePortageRepris.Refusee(ligne.numero(), LectureReprise.FIN_ANTERIEURE);
            }
            if (levee.filter(fin -> fin.fin().isBefore(limite)).isPresent()) {
                return new LignePortageRepris.HorsProfondeur(ligne.numero());
            }
            return new LignePortageRepris.Lue(ligne.numero(), ligne.valeur(ChampPortageRepris.IDENTIFIANT).orElseThrow(),
                    ligne.valeur(ChampPortageRepris.AGENT).orElseThrow(), debut, levee);
        }

        private Optional<LocalDate> date(Optional<String> texte) {
            try {
                return texte.map(jour -> LocalDate.parse(jour, format));
            } catch (DateTimeException illisible) {
                return Optional.empty();
            }
        }
    }
}
