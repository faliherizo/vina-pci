package ca.vinaitsolution.pci.integration.domaine.service;

import ca.vinaitsolution.pci.integration.domaine.valeur.ChampPrecautionReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.DescriptionReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.IdentiteReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.PorteeReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.LignePrecautionReprise;

import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.List;
import java.util.Optional;

/**
 * Lit un fichier de reprise des précautions additionnelles (ST-48, ADR 0050), sur la lecture commune {@link LectureReprise}. Les
 * dates portent l'heure ; un format sans heure donne minuit. Une ligne est refusée pour son premier défaut (valeur obligatoire vide,
 * valeur trop longue, date illisible, levée incomplète, fin antérieure au début) ; une précaution levée avant la date de la portée
 * choisie par le pilote (ST-52) est hors portée.
 */
public final class LecturePrecautionsReprises {

    private LecturePrecautionsReprises() {
    }

    public static List<LignePrecautionReprise> lire(String contenu, DescriptionReprise<ChampPrecautionReprise> description,
                                                    PorteeReprise portee) {
        DateTimeFormatter format = new DateTimeFormatterBuilder().appendPattern(description.formatDate())
                .parseDefaulting(ChronoField.HOUR_OF_DAY, 0).parseDefaulting(ChronoField.MINUTE_OF_HOUR, 0).toFormatter();
        Lecteur lecteur = new Lecteur(description.donnees(), format, portee.depuis().atStartOfDay());
        return LectureReprise.lire(contenu, description).stream().map(lecteur::lire).toList();
    }

    /** Données d'identification facultatives de l'usager (ST-53). */
    private static final LectureIdentite.Champs<ChampPrecautionReprise> IDENTITE = new LectureIdentite.Champs<>(ChampPrecautionReprise.NOM,
            ChampPrecautionReprise.PRENOM, ChampPrecautionReprise.NAISSANCE);

    /** Lecture d'une ligne selon le format des dates et la limite de profondeur. */
    private record Lecteur(List<ChampPrecautionReprise> donnees, DateTimeFormatter format, LocalDateTime limite) {

        LignePrecautionReprise lire(LectureReprise.Ligne<ChampPrecautionReprise> ligne) {
            Optional<String> defaut = ligne.defaut(donnees);
            LectureIdentite.Issue identite = LectureIdentite.lire(ligne, IDENTITE, format);
            if (defaut.or(identite::defaut).isPresent()) {
                return new LignePrecautionReprise.Refusee(ligne.numero(), defaut.or(identite::defaut).orElseThrow());
            }
            Optional<LocalDateTime> debut = moment(ligne.valeur(ChampPrecautionReprise.DEBUT));
            Optional<String> finLue = ligne.valeur(ChampPrecautionReprise.FIN);
            Optional<LocalDateTime> fin = moment(finLue);
            if (debut.isEmpty() || finLue.isPresent() && fin.isEmpty()) {
                return new LignePrecautionReprise.Refusee(ligne.numero(), ConversionCsvAdt.DATE_ILLISIBLE);
            }
            Optional<String> motif = ligne.valeur(ChampPrecautionReprise.MOTIF_LEVEE);
            if (fin.isPresent() != motif.isPresent()) {
                return new LignePrecautionReprise.Refusee(ligne.numero(), LectureReprise.LEVEE_INCOMPLETE);
            }
            return periode(ligne, debut.get(), fin.map(moment -> new LignePrecautionReprise.Levee(moment, motif.orElseThrow())),
                    identite.identite());
        }

        private LignePrecautionReprise periode(LectureReprise.Ligne<ChampPrecautionReprise> ligne, LocalDateTime debut,
                                               Optional<LignePrecautionReprise.Levee> levee, Optional<IdentiteReprise> identite) {
            if (levee.filter(fin -> fin.fin().isBefore(debut)).isPresent()) {
                return new LignePrecautionReprise.Refusee(ligne.numero(), LectureReprise.FIN_ANTERIEURE);
            }
            if (levee.filter(fin -> fin.fin().isBefore(limite)).isPresent()) {
                return new LignePrecautionReprise.HorsProfondeur(ligne.numero());
            }
            return new LignePrecautionReprise.Lue(ligne.numero(), ligne.valeur(ChampPrecautionReprise.IDENTIFIANT).orElseThrow(),
                    new LignePrecautionReprise.Codes(ligne.valeur(ChampPrecautionReprise.INSTALLATION).orElseThrow(),
                            ligne.valeur(ChampPrecautionReprise.TYPE).orElseThrow(), ligne.valeur(ChampPrecautionReprise.MOTIF).orElseThrow()),
                    debut, levee, identite);
        }

        private Optional<LocalDateTime> moment(Optional<String> texte) {
            try {
                return texte.map(valeur -> LocalDateTime.parse(valeur, format));
            } catch (DateTimeException illisible) {
                return Optional.empty();
            }
        }
    }
}
