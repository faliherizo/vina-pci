package ca.vinaitsolution.pci.integration.domaine.service;

import ca.vinaitsolution.pci.integration.domaine.valeur.ChampCasRepris;
import ca.vinaitsolution.pci.integration.domaine.valeur.DescriptionReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.PorteeReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.LigneCasRepris;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Lit un fichier de reprise des cas de surveillance (ST-49, ADR 0050), sur la lecture commune {@link LectureReprise}. La date de
 * début est un jour ; un format qui porte aussi l'heure est admis, l'heure est ignorée. Une ligne est refusée pour son premier défaut
 * (valeur obligatoire vide, valeur trop longue, date illisible) ; un cas n'a pas de fin, la portée choisie par le pilote (ST-52) porte
 * donc sur son début.
 */
public final class LectureCasRepris {

    private LectureCasRepris() {
    }

    public static List<LigneCasRepris> lire(String contenu, DescriptionReprise<ChampCasRepris> description, PorteeReprise portee) {
        Lecteur lecteur = new Lecteur(description.donnees(), description.formatDates(), portee.depuis());
        return LectureReprise.lire(contenu, description).stream().map(lecteur::lire).toList();
    }

    /** Lecture d'une ligne selon le format des dates et la limite de profondeur. */
    private record Lecteur(List<ChampCasRepris> donnees, DateTimeFormatter format, LocalDate limite) {

        LigneCasRepris lire(LectureReprise.Ligne<ChampCasRepris> ligne) {
            Optional<String> defaut = ligne.defaut(donnees);
            if (defaut.isPresent()) {
                return new LigneCasRepris.Refusee(ligne.numero(), defaut.get());
            }
            Optional<LocalDate> debut = date(ligne.valeur(ChampCasRepris.DEBUT).orElseThrow());
            if (debut.isEmpty()) {
                return new LigneCasRepris.Refusee(ligne.numero(), ConversionCsvAdt.DATE_ILLISIBLE);
            }
            if (debut.get().isBefore(limite)) {
                return new LigneCasRepris.HorsProfondeur(ligne.numero());
            }
            return new LigneCasRepris.Lu(ligne.numero(), ligne.valeur(ChampCasRepris.IDENTIFIANT).orElseThrow(),
                    new LigneCasRepris.Codes(ligne.valeur(ChampCasRepris.INSTALLATION).orElseThrow(),
                            ligne.valeur(ChampCasRepris.PROGRAMME).orElseThrow(), ligne.valeur(ChampCasRepris.ETAT).orElseThrow()),
                    debut.get());
        }

        private Optional<LocalDate> date(String texte) {
            try {
                return Optional.of(LocalDate.parse(texte, format));
            } catch (DateTimeException illisible) {
                return Optional.empty();
            }
        }
    }
}
