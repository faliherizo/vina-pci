package ca.vinaitsolution.pci.integration.domaine;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.integration.domaine.service.GabaritReprise;
import ca.vinaitsolution.pci.integration.domaine.service.LectureCasRepris;
import ca.vinaitsolution.pci.integration.domaine.valeur.PorteeReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.ChampCasRepris;
import ca.vinaitsolution.pci.integration.domaine.valeur.DescriptionReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.LigneCasRepris;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.util.Optional;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

/** Reprise des cas de surveillance du système maison (ST-49) : gabarit (CA-1), lecture des lignes (R-1, R-2), profondeur (CA-7), masquage (R-9). */
class RepriseCasDomaineTest {

    private static final LocalDate AUJOURDHUI = LocalDate.parse("2026-12-05");
    private static final PorteeReprise PORTEE = PorteeReprise.de(Optional.empty(), List.of(), AUJOURDHUI);
    private static final String ENTETE = "identifiant,installation,programme,etat,debut";
    private static final DescriptionReprise<ChampCasRepris> GABARIT = DescriptionReprise.GABARIT_CAS;
    private static final LigneCasRepris.Codes CODES = new LigneCasRepris.Codes("HULL", "BSARM", "CONF");

    private static LigneCasRepris ligne(String donnees) {
        return LectureCasRepris.lire(ENTETE + "\n" + donnees + "\n", GABARIT, PORTEE).getFirst();
    }

    @Test
    void doitPublierUnGabaritFictifQueLaLectureAccepte() {
        // Act
        List<LigneCasRepris> lignes = LectureCasRepris.lire(GabaritReprise.cas(), GABARIT, PORTEE);

        // Assert
        assertThat(GabaritReprise.cas()).startsWith(ENTETE + "\r\n").contains("FICTIF-0001").contains("FICTIF-0002");
        assertThat(lignes).hasSize(2).allMatch(LigneCasRepris.Lu.class::isInstance);
    }

    @Test
    void doitLireChaqueCasDansLaProfondeur() {
        // Arrange
        String fichier = ENTETE + "\nD-1, HULL ,BSARM,CONF,2025-03-14\nD-2,HULL,DACD,EXCLU,2025-01-06\n";

        // Act
        List<LigneCasRepris> lignes = LectureCasRepris.lire(fichier, GABARIT, PORTEE);

        // Assert
        assertThat(lignes).containsExactly(new LigneCasRepris.Lu(2, "D-1", CODES, LocalDate.parse("2025-03-14")),
                new LigneCasRepris.Lu(3, "D-2", new LigneCasRepris.Codes("HULL", "DACD", "EXCLU"), LocalDate.parse("2025-01-06")));
    }

    /** R-1 : premier défaut de la ligne, dans l'ordre des contrôles. */
    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        ",HULL,BSARM,CONF,2025-03-14 | integration.reprise.valeur-manquante",
        "D-1,,BSARM,CONF,2025-03-14 | integration.reprise.valeur-manquante",
        "D-1,HULL,,CONF,2025-03-14 | integration.reprise.valeur-manquante",
        "D-1,HULL,BSARM,,2025-03-14 | integration.reprise.valeur-manquante",
        "D-1,HULL,BSARM,CONF, | integration.reprise.valeur-manquante",
        "D-1,INSTALLATION-AU-CODE-BIEN-TROP-LONG,BSARM,CONF,2025-03-14 | integration.reprise.valeur-trop-longue",
        "D-1,HULL,BSARM,CONF,14/03/2025 | integration.csv.date-illisible"})
    void doitRefuserUneLignePourSonPremierDefaut(String donnees, String code) {
        // Act
        LigneCasRepris lue = ligne(donnees);

        // Assert
        assertThat(lue).isEqualTo(new LigneCasRepris.Refusee(2, code));
    }

    @Test
    void doitCompterHorsProfondeurUnCasDebuteAvantDeuxAns() {
        // Act
        LigneCasRepris ancien = ligne("D-1,HULL,BSARM,CONF,2024-12-04");

        // Assert
        assertThat(ancien).isEqualTo(new LigneCasRepris.HorsProfondeur(2));
    }

    @Test
    void doitLireUnCasDebuteLeJourMemeDeLaProfondeur() {
        // Act
        LigneCasRepris limite = ligne("D-1,HULL,BSARM,CONF,2024-12-05");

        // Assert
        assertThat(limite).isEqualTo(new LigneCasRepris.Lu(2, "D-1", CODES, LocalDate.parse("2024-12-05")));
    }

    @Test
    void doitLireUnFichierDecritAvecDesDatesEtHeures() {
        // Arrange
        DescriptionReprise<ChampCasRepris> decrite = GABARIT.decrite(';', Map.of(ChampCasRepris.IDENTIFIANT, "dossier",
                ChampCasRepris.INSTALLATION, "site", ChampCasRepris.PROGRAMME, "prog", ChampCasRepris.ETAT, "statut",
                ChampCasRepris.DEBUT, "depuis"), "dd/MM/yyyy HH:mm");

        // Act
        List<LigneCasRepris> lignes = LectureCasRepris.lire("statut;dossier;site;prog;depuis\nCONF;D-9;HULL;BSARM;14/03/2025 08:30",
                decrite, PORTEE);

        // Assert
        assertThat(lignes).containsExactly(new LigneCasRepris.Lu(2, "D-9", CODES, LocalDate.parse("2025-03-14")));
    }

    @Test
    void doitExigerLaColonneDeChaqueDonneeDesCas() {
        // Act
        List<ErreurChamp> refus = assertThatExceptionOfType(ValidationEchouee.class)
                .isThrownBy(() -> GABARIT.decrite(',', Map.of(ChampCasRepris.IDENTIFIANT, "dossier"), "yyyy-MM-dd")).actual().erreurs();

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("description.colonnes", "integration.reprise.colonne-requise"));
    }

    @Test
    void doitDecrireLEnteteDuGabaritDesCas() {
        // Act
        String entete = GABARIT.entete();

        // Assert
        assertThat(entete).isEqualTo(ENTETE);
    }

    @ParameterizedTest
    @CsvSource({"IDENTIFIANT, 64", "INSTALLATION, 30", "PROGRAMME, 100", "ETAT, 100", "DEBUT, 30"})
    void doitBornerEtExigerChaqueDonneeDesCas(ChampCasRepris champ, int longueurMaximale) {
        // Act
        List<Object> bornes = List.of(champ.estRequis(), champ.longueurMaximale());

        // Assert
        assertThat(bornes).containsExactly(true, longueurMaximale);
    }

    @Test
    void doitRefuserUnFichierDeCasSansUneColonneDuGabarit() {
        // Act
        List<ErreurChamp> refus = assertThatExceptionOfType(ValidationEchouee.class)
                .isThrownBy(() -> LectureCasRepris.lire("identifiant,installation,programme,debut\nD-1,HULL,BSARM,2025-03-14", GABARIT,
                        PORTEE)).actual().erreurs();

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("contenu", "integration.csv.colonne-absente"));
    }

    @Test
    void doitMasquerLIdentifiantDUnCasLu() {
        // Arrange
        LigneCasRepris.Lu lu = new LigneCasRepris.Lu(4, "NAM-SECRET", CODES, AUJOURDHUI);

        // Act
        String texte = lu.toString();

        // Assert
        assertThat(texte).isEqualTo("Lu[numero=4, identifiant=***]").doesNotContain("NAM-SECRET");
    }

    static Stream<ThrowingCallable> valeursObligatoires() {
        return Stream.of(() -> new LigneCasRepris.Lu(2, null, CODES, AUJOURDHUI), () -> new LigneCasRepris.Lu(2, "D-1", null, AUJOURDHUI),
                () -> new LigneCasRepris.Lu(2, "D-1", CODES, null), () -> new LigneCasRepris.Codes(null, "P", "E"),
                () -> new LigneCasRepris.Codes("I", null, "E"), () -> new LigneCasRepris.Codes("I", "P", null),
                () -> new LigneCasRepris.Refusee(2, null));
    }

    @ParameterizedTest
    @MethodSource("valeursObligatoires")
    void doitRefuserUneValeurObligatoireAbsente(ThrowingCallable construction) {
        // Act & Assert
        assertThatNullPointerException().isThrownBy(construction);
    }
}
