package ca.vinaitsolution.pci.integration.domaine;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.integration.domaine.service.GabaritReprise;
import ca.vinaitsolution.pci.integration.domaine.service.LectureReprise;
import ca.vinaitsolution.pci.integration.domaine.service.LecturePrecautionsReprises;
import ca.vinaitsolution.pci.integration.domaine.valeur.PorteeReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.ChampPrecautionReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.DescriptionReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.ComplementsRepris;
import ca.vinaitsolution.pci.integration.domaine.valeur.IdentiteReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.OrigineReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.LignePrecautionReprise;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Reprise des précautions du système maison (ST-48) : gabarit (CA-1), lecture des lignes (R-1, R-2), profondeur (CA-7), masquage (R-9). */
class ReprisePrecautionsDomaineTest {

    private static final LocalDate AUJOURDHUI = LocalDate.parse("2026-12-05");
    private static final PorteeReprise PORTEE = PorteeReprise.de(Optional.empty(), List.of(), AUJOURDHUI);
    private static final String ENTETE = "identifiant,installation,type,motif,debut,fin,motif_levee";
    private static final DescriptionReprise<ChampPrecautionReprise> GABARIT = DescriptionReprise.GABARIT_PRECAUTIONS;
    private static final Map<ChampPrecautionReprise, String> REQUISES = Map.of(ChampPrecautionReprise.IDENTIFIANT, "dossier",
            ChampPrecautionReprise.INSTALLATION, "site", ChampPrecautionReprise.TYPE, "isolement", ChampPrecautionReprise.MOTIF, "raison",
            ChampPrecautionReprise.DEBUT, "depuis");

    private static LignePrecautionReprise ligne(String donnees) {
        return LecturePrecautionsReprises.lire(ENTETE + "\n" + donnees + "\n", GABARIT, PORTEE).getFirst();
    }

    @Test
    void doitPublierUnGabaritFictifQueLaLectureAccepte() {
        // Act
        List<LignePrecautionReprise> lignes = LecturePrecautionsReprises.lire(GabaritReprise.precautions(), GABARIT, PORTEE);

        // Assert
        assertThat(GabaritReprise.precautions()).startsWith(ENTETE + "\r\n").contains("FICTIF-0001").contains("FICTIF-0002");
        assertThat(lignes).hasSize(2).allMatch(LignePrecautionReprise.Lue.class::isInstance);
    }

    @Test
    void doitLireUnePrecautionEnCoursEtUnePrecautionLeveeDansLaProfondeur() {
        // Arrange
        String fichier = ENTETE + "\nD-1, HULL ,CONTACT,SARM,2025-03-14 08:30,,\nD-2,HULL,GOUTTES,GRIPPE,2025-01-06 14:00,2025-01-13 09:00,FIN\n";

        // Act
        List<LignePrecautionReprise> lignes = LecturePrecautionsReprises.lire(fichier, GABARIT, PORTEE);

        // Assert
        assertThat(lignes).containsExactly(
                new LignePrecautionReprise.Lue(2, "D-1", new LignePrecautionReprise.Codes("HULL", "CONTACT", "SARM"),
                        LocalDateTime.parse("2025-03-14T08:30"), Optional.empty(), ComplementsRepris.AUCUN),
                new LignePrecautionReprise.Lue(3, "D-2", new LignePrecautionReprise.Codes("HULL", "GOUTTES", "GRIPPE"),
                        LocalDateTime.parse("2025-01-06T14:00"),
                        Optional.of(new LignePrecautionReprise.Levee(LocalDateTime.parse("2025-01-13T09:00"), "FIN")), ComplementsRepris.AUCUN));
    }

    /** R-1 : premier défaut de la ligne, dans l'ordre des contrôles. */
    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "D-1,,CONTACT,SARM,2025-03-14 08:30,, | integration.reprise.valeur-manquante",
        "D-1,HULL,CONTACT,,2025-03-14 08:30,, | integration.reprise.valeur-manquante",
        "D-1,INSTALLATION-AU-CODE-BIEN-TROP-LONG,CONTACT,SARM,2025-03-14 08:30,, | integration.reprise.valeur-trop-longue",
        "D-1,HULL,CONTACT,SARM,14/03/2025,, | integration.csv.date-illisible",
        "D-1,HULL,CONTACT,SARM,2025-03-14 08:30,hier, | integration.csv.date-illisible",
        "D-1,HULL,CONTACT,SARM,2025-03-14 08:30,2025-03-20 10:00, | integration.reprise.levee-incomplete",
        "D-1,HULL,CONTACT,SARM,2025-03-14 08:30,,FIN | integration.reprise.levee-incomplete",
        "D-1,HULL,CONTACT,SARM,2025-03-14 08:30,2025-03-14 08:00,FIN | integration.reprise.fin-anterieure"})
    void doitRefuserUneLignePourSonPremierDefaut(String donnees, String code) {
        // Act
        LignePrecautionReprise lue = ligne(donnees);

        // Assert
        assertThat(lue).isEqualTo(new LignePrecautionReprise.Refusee(2, code));
    }

    @Test
    void doitCompterHorsProfondeurUnePrecautionLeveeAvantDeuxAns() {
        // Act
        LignePrecautionReprise ancienne = ligne("D-1,HULL,CONTACT,SARM,2020-01-01 08:00,2024-12-04 23:59,FIN");

        // Assert
        assertThat(ancienne).isEqualTo(new LignePrecautionReprise.HorsProfondeur(2));
    }

    @Test
    void doitLireUnePrecautionLeveeLeJourMemeDeLaProfondeur() {
        // Act
        LignePrecautionReprise limite = ligne("D-1,HULL,CONTACT,SARM,2020-01-01 08:00,2024-12-05 00:00,FIN");

        // Assert
        assertThat(limite).isInstanceOf(LignePrecautionReprise.Lue.class);
    }

    @Test
    void doitLireUnFichierDecritAvecDesDatesSansHeure() {
        // Arrange
        DescriptionReprise<ChampPrecautionReprise> decrite = GABARIT.decrite(';', REQUISES, "dd/MM/yyyy");

        // Act
        List<LignePrecautionReprise> lignes = LecturePrecautionsReprises.lire("raison;dossier;site;isolement;depuis\nSARM;D-9;HULL;CONTACT;14/03/2025",
                decrite, PORTEE);

        // Assert
        assertThat(lignes).singleElement().isEqualTo(new LignePrecautionReprise.Lue(2, "D-9",
                new LignePrecautionReprise.Codes("HULL", "CONTACT", "SARM"), LocalDateTime.parse("2025-03-14T00:00"), Optional.empty(), ComplementsRepris.AUCUN));
    }

    @Test
    void doitExigerLesColonnesDesDonneesObligatoiresDesPrecautions() {
        // Act
        List<ErreurChamp> refus = assertThatExceptionOfType(ValidationEchouee.class)
                .isThrownBy(() -> GABARIT.decrite(',', Map.of(ChampPrecautionReprise.IDENTIFIANT, "dossier"), "yyyy-MM-dd")).actual().erreurs();

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("description.colonnes", "integration.reprise.colonne-requise"));
    }

    @Test
    void doitDecrireLEnteteDuGabaritDesPrecautions() {
        // Act
        String entete = GABARIT.entete();

        // Assert
        assertThat(entete).isEqualTo(ENTETE);
    }

    @Test
    void doitDecrireToutesLesDonneesDesPrecautionsDansLOrdreDuGabarit() {
        // Act
        List<ChampPrecautionReprise> donnees = GABARIT.donnees();

        // Assert
        assertThat(donnees).containsExactly(ChampPrecautionReprise.values());
    }

    @ParameterizedTest
    @CsvSource({"IDENTIFIANT, true, 64", "INSTALLATION, true, 30", "TYPE, true, 100", "MOTIF, true, 100", "DEBUT, true, 30",
        "FIN, false, 30", "MOTIF_LEVEE, false, 100"})
    void doitBornerChaqueDonneeDesPrecautions(ChampPrecautionReprise champ, boolean estRequis, int longueurMaximale) {
        // Act
        List<Object> bornes = List.of(champ.estRequis(), champ.longueurMaximale());

        // Assert
        assertThat(bornes).containsExactly(estRequis, longueurMaximale);
    }

    @Test
    void doitRefuserUnFichierDePrecautionsSansUneColonneDuGabarit() {
        // Act
        List<ErreurChamp> refus = assertThatExceptionOfType(ValidationEchouee.class)
                .isThrownBy(() -> LecturePrecautionsReprises.lire("identifiant,type,motif,debut\nD-1,CONTACT,SARM,2025-03-14 08:30", GABARIT,
                        PORTEE)).actual().erreurs();

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("contenu", "integration.csv.colonne-absente"));
    }

    @Test
    void doitMasquerLIdentifiantDUnePrecautionLue() {
        // Arrange
        LignePrecautionReprise.Lue lue = new LignePrecautionReprise.Lue(4, "NAM-SECRET", new LignePrecautionReprise.Codes("HULL", "C", "S"),
                AUJOURDHUI.atStartOfDay(), Optional.empty(), ComplementsRepris.AUCUN);

        // Act
        String texte = lue.toString();

        // Assert
        assertThat(texte).isEqualTo("Lue[numero=4, identifiant=***]").doesNotContain("NAM-SECRET");
    }

    @Test
    void doitMasquerLesValeursDUneLigneDuFichier() {
        // Arrange
        LectureReprise.Ligne<ChampPrecautionReprise> brute = new LectureReprise.Ligne<>(3, List.of("NAM-SECRET"),
                Map.of(ChampPrecautionReprise.IDENTIFIANT, 0));

        // Act
        String texte = brute.toString();

        // Assert
        assertThat(texte).isEqualTo("Ligne[numero=3, valeurs=***]").doesNotContain("NAM-SECRET");
    }

    /** ST-53, CA-1 : avec le gabarit (dates avec heure), la naissance désignée se lit au format ISO ; identité partielle refusée. */
    @Test
    void doitLireLIdentiteDesignee() {
        // Arrange
        Map<ChampPrecautionReprise, String> colonnes = new HashMap<>(GABARIT.colonnes());
        colonnes.putAll(Map.of(ChampPrecautionReprise.NOM, "nom", ChampPrecautionReprise.PRENOM, "prenom",
                ChampPrecautionReprise.NAISSANCE, "naissance"));
        DescriptionReprise<ChampPrecautionReprise> decrite = GABARIT.decrite(',', colonnes, "yyyy-MM-dd HH:mm");
        String fichier = ENTETE + ",nom,prenom,naissance\nD-1,HULL,CONTACT,SARM,2025-03-14 08:30,,,Tremblay,Lise,1950-05-02\n"
                + "D-2,HULL,CONTACT,SARM,2025-03-14 08:30,,,Tremblay,,\n";

        // Act
        List<LignePrecautionReprise> lignes = LecturePrecautionsReprises.lire(fichier, decrite, PORTEE);

        // Assert
        assertThat(lignes).containsExactly(
                new LignePrecautionReprise.Lue(2, "D-1", new LignePrecautionReprise.Codes("HULL", "CONTACT", "SARM"),
                        LocalDateTime.parse("2025-03-14T08:30"), Optional.empty(),
                                new ComplementsRepris(Optional.of(new IdentiteReprise("Tremblay", "Lise", LocalDate.parse("1950-05-02"))), OrigineReprise.AUCUNE)),
                new LignePrecautionReprise.Refusee(3, "integration.reprise.identite-incomplete"));
    }

    /** ST-54, CA-1 : notes (sur plusieurs lignes) et prélèvement d'origine désignés sont lus ; un prélèvement incomplet est refusé. */
    @Test
    void doitLireLOrigineDesignee() {
        // Arrange
        Map<ChampPrecautionReprise, String> colonnes = new HashMap<>(GABARIT.colonnes());
        colonnes.putAll(Map.of(ChampPrecautionReprise.NOTES, "notes", ChampPrecautionReprise.PRELEVEMENT, "preleve",
                ChampPrecautionReprise.RESULTAT, "resultat"));
        DescriptionReprise<ChampPrecautionReprise> decrite = GABARIT.decrite(',', colonnes, "yyyy-MM-dd HH:mm");
        String fichier = ENTETE + ",notes,preleve,resultat\nD-1,HULL,CONTACT,SARM,2025-03-14 08:30,,,\"Isolement maintenu.\nSuivi\","
                + "2025-03-10 00:00,SARM détecté\nD-2,HULL,CONTACT,SARM,2025-03-14 08:30,,,,2025-03-10 00:00,\n";

        // Act
        List<LignePrecautionReprise> lignes = LecturePrecautionsReprises.lire(fichier, decrite, PORTEE);

        // Assert
        assertThat(lignes).containsExactly(
                new LignePrecautionReprise.Lue(2, "D-1", new LignePrecautionReprise.Codes("HULL", "CONTACT", "SARM"),
                        LocalDateTime.parse("2025-03-14T08:30"), Optional.empty(), new ComplementsRepris(Optional.empty(),
                        new OrigineReprise(Optional.of("Isolement maintenu.\nSuivi"), Optional.of(new OrigineReprise.Prelevement(
                                LocalDate.parse("2025-03-10"), "SARM détecté"))))),
                new LignePrecautionReprise.Refusee(3, "integration.reprise.prelevement-incomplet"));
    }
}
