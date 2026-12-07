package ca.vinaitsolution.pci.integration.domaine.service;

import ca.vinaitsolution.pci.integration.domaine.valeur.ChampPortageRepris;
import ca.vinaitsolution.pci.integration.domaine.valeur.DescriptionReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.ComplementsRepris;
import ca.vinaitsolution.pci.integration.domaine.valeur.PorteeReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.LignePortageRepris;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Lit un fichier de reprise des portages décrit par le pilote ou au gabarit (ST-47, ADR 0050), sur la lecture commune
 * {@link LectureReprise} (bornes du fichier, valeur obligatoire vide, valeur trop longue). Une ligne est ensuite refusée pour son
 * premier défaut (date illisible, levée incomplète, fin antérieure au début) ; un portage levé avant la date de la portée choisie par
 * le pilote, ou dont l'agent n'est pas retenu (ST-52), est hors portée.
 */
public final class LecturePortagesRepris {

    public static final int MAXIMUM = LectureReprise.MAXIMUM;
    public static final int CARACTERES_MAXIMUM = LectureReprise.CARACTERES_MAXIMUM;

    private LecturePortagesRepris() {
    }

    public static List<LignePortageRepris> lire(String contenu, DescriptionReprise<ChampPortageRepris> description, PorteeReprise portee) {
        Lecteur lecteur = new Lecteur(description.donnees(), description.formatDates(), portee);
        return LectureReprise.lire(contenu, description).stream().map(lecteur::lire).toList();
    }

    /** Origine facultative (ST-54). */
    private static final LectureOrigine.Champs<ChampPortageRepris> ORIGINE = new LectureOrigine.Champs<>(ChampPortageRepris.NOTES,
            ChampPortageRepris.PRELEVEMENT, ChampPortageRepris.RESULTAT);

    /** Données d'identification facultatives de l'usager (ST-53). */
    private static final LectureIdentite.Champs<ChampPortageRepris> IDENTITE = new LectureIdentite.Champs<>(ChampPortageRepris.NOM,
            ChampPortageRepris.PRENOM, ChampPortageRepris.NAISSANCE);

    /** Lecture d'une ligne selon le format des dates et la portée de la reprise. */
    private record Lecteur(List<ChampPortageRepris> donnees, DateTimeFormatter format, PorteeReprise portee) {

        LignePortageRepris lire(LectureReprise.Ligne<ChampPortageRepris> ligne) {
            LectureIdentite.Issue identite = LectureIdentite.lire(ligne, IDENTITE, format);
            LectureOrigine.Issue origine = LectureOrigine.lire(ligne, ORIGINE, format);
            Optional<String> defaut = ligne.defaut(donnees).or(identite::defaut).or(origine::defaut);
            if (defaut.isPresent()) {
                return new LignePortageRepris.Refusee(ligne.numero(), defaut.orElseThrow());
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
            return levee(ligne, debut.get(), fin.map(jour -> new LignePortageRepris.Levee(jour, motif.orElseThrow())),
                    new ComplementsRepris(identite.identite(), origine.origine()));
        }

        private LignePortageRepris levee(LectureReprise.Ligne<ChampPortageRepris> ligne, LocalDate debut,
                                         Optional<LignePortageRepris.Levee> levee, ComplementsRepris complements) {
            if (levee.filter(fin -> fin.fin().isBefore(debut)).isPresent()) {
                return new LignePortageRepris.Refusee(ligne.numero(), LectureReprise.FIN_ANTERIEURE);
            }
            String agent = ligne.valeur(ChampPortageRepris.AGENT).orElseThrow();
            if (levee.filter(fin -> portee.estAvant(fin.fin())).isPresent() || !portee.retient(agent)) {
                return new LignePortageRepris.HorsProfondeur(ligne.numero());
            }
            return new LignePortageRepris.Lue(ligne.numero(), ligne.valeur(ChampPortageRepris.IDENTIFIANT).orElseThrow(),
                    agent, debut, levee, complements);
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
