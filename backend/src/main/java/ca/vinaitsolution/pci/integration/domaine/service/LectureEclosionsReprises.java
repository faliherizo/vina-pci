package ca.vinaitsolution.pci.integration.domaine.service;

import ca.vinaitsolution.pci.integration.domaine.valeur.ChampEclosionReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.DescriptionReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.PorteeReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.LigneEclosionReprise;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Lit un fichier de reprise des éclosions (ST-50, ADR 0050), sur la lecture commune {@link LectureReprise}. Les dates sont des jours ;
 * un format qui porte aussi l'heure est admis, l'heure est ignorée. Installations et mesures sont des listes de codes séparés par
 * {@value #SEPARATEUR_CODES} (blancs retirés, codes vides ignorés, doublons fusionnés). Une ligne est refusée pour son premier défaut
 * (valeur obligatoire vide ou liste d'installations sans code, valeur trop longue, date illisible, clôture antérieure au début) ; une
 * éclosion clôturée avant la date de la portée choisie par le pilote (ST-52) est hors portée, une éclosion ouverte ne l'est jamais.
 */
public final class LectureEclosionsReprises {

    /** Séparateur des codes d'une liste dans une même colonne (installations, mesures). */
    public static final String SEPARATEUR_CODES = "|";

    private LectureEclosionsReprises() {
    }

    public static List<LigneEclosionReprise> lire(String contenu, DescriptionReprise<ChampEclosionReprise> description,
                                                  PorteeReprise portee) {
        Lecteur lecteur = new Lecteur(description.donnees(), description.formatDates(), portee.depuis());
        return LectureReprise.lire(contenu, description).stream().map(lecteur::lire).toList();
    }

    /** Codes d'une liste : découpés au séparateur, sans blancs, sans vides, sans répétition, dans l'ordre du fichier. */
    static List<String> codes(Optional<String> liste) {
        return liste.stream().flatMap(texte -> Arrays.stream(texte.split(Pattern.quote(SEPARATEUR_CODES)))).map(String::strip)
                .filter(code -> !code.isEmpty()).distinct().toList();
    }

    /** Lecture d'une ligne selon le format des dates et la limite de profondeur. */
    private record Lecteur(List<ChampEclosionReprise> donnees, DateTimeFormatter format, LocalDate limite) {

        LigneEclosionReprise lire(LectureReprise.Ligne<ChampEclosionReprise> ligne) {
            List<String> installations = codes(ligne.valeur(ChampEclosionReprise.INSTALLATIONS));
            Optional<String> defaut = ligne.defaut(donnees).or(() -> installations.isEmpty()
                    ? Optional.of(LectureReprise.VALEUR_MANQUANTE) : Optional.empty());
            if (defaut.isPresent()) {
                return new LigneEclosionReprise.Refusee(ligne.numero(), defaut.get());
            }
            Optional<LocalDate> debut = date(ligne.valeur(ChampEclosionReprise.DEBUT));
            Optional<String> clotureLue = ligne.valeur(ChampEclosionReprise.CLOTURE);
            Optional<LocalDate> cloture = date(clotureLue);
            if (debut.isEmpty() || clotureLue.isPresent() && cloture.isEmpty()) {
                return new LigneEclosionReprise.Refusee(ligne.numero(), ConversionCsvAdt.DATE_ILLISIBLE);
            }
            return periode(ligne, installations, new LigneEclosionReprise.Periode(debut.get(), cloture));
        }

        private LigneEclosionReprise periode(LectureReprise.Ligne<ChampEclosionReprise> ligne, List<String> installations,
                                             LigneEclosionReprise.Periode periode) {
            if (periode.cloture().filter(fin -> fin.isBefore(periode.debut())).isPresent()) {
                return new LigneEclosionReprise.Refusee(ligne.numero(), LectureReprise.FIN_ANTERIEURE);
            }
            if (periode.cloture().filter(fin -> fin.isBefore(limite)).isPresent()) {
                return new LigneEclosionReprise.HorsProfondeur(ligne.numero());
            }
            return new LigneEclosionReprise.Lue(ligne.numero(), ligne.valeur(ChampEclosionReprise.NUMERO).orElseThrow(),
                    new LigneEclosionReprise.Codes(installations, ligne.valeur(ChampEclosionReprise.CATEGORIE).orElseThrow(),
                            ligne.valeur(ChampEclosionReprise.AGENT), codes(ligne.valeur(ChampEclosionReprise.MESURES))), periode);
        }

        private Optional<LocalDate> date(Optional<String> texte) {
            try {
                return texte.map(valeur -> LocalDate.parse(valeur, format));
            } catch (DateTimeException illisible) {
                return Optional.empty();
            }
        }
    }
}
