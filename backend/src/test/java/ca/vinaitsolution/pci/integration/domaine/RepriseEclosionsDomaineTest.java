package ca.vinaitsolution.pci.integration.domaine;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.integration.domaine.service.GabaritReprise;
import ca.vinaitsolution.pci.integration.domaine.service.LectureEclosionsReprises;
import ca.vinaitsolution.pci.integration.domaine.valeur.PorteeReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.ChampEclosionReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.DescriptionReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.LigneEclosionReprise;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

/** Reprise des éclosions du système maison (ST-50) : gabarit (CA-1), lecture des lignes et des listes (R-1, R-2), profondeur (CA-7). */
class RepriseEclosionsDomaineTest {

    private static final LocalDate AUJOURDHUI = LocalDate.parse("2026-12-05");
    private static final PorteeReprise PORTEE = PorteeReprise.de(Optional.empty(), List.of(), AUJOURDHUI);
    private static final String ENTETE = "numero,installations,categorie,agent,mesures,debut,cloture";
    private static final DescriptionReprise<ChampEclosionReprise> GABARIT = DescriptionReprise.GABARIT_ECLOSIONS;
    private static final LigneEclosionReprise.Codes CODES = new LigneEclosionReprise.Codes(List.of("HULL", "GAT"), "COURTE",
            Optional.of("NORO"), List.of("ISOL", "COH"));
    private static final LigneEclosionReprise.Periode PERIODE = new LigneEclosionReprise.Periode(LocalDate.parse("2025-03-14"),
            Optional.empty());

    private static LigneEclosionReprise ligne(String donnees) {
        return LectureEclosionsReprises.lire(ENTETE + "\n" + donnees + "\n", GABARIT, PORTEE).getFirst();
    }

    @Test
    void doitPublierUnGabaritFictifQueLaLectureAccepte() {
        // Arrange
        String gabarit = GabaritReprise.eclosions();

        // Act
        List<LigneEclosionReprise> lignes = LectureEclosionsReprises.lire(gabarit, GABARIT, PORTEE);

        // Assert
        assertThat(gabarit).startsWith(ENTETE + "\r\n").contains("FICTIF-ECL-01").contains("FICTIF-ECL-02");
        assertThat(lignes).hasSize(2).allMatch(LigneEclosionReprise.Lue.class::isInstance);
    }

    @Test
    void doitLireChaqueEclosionAvecSesListesDeCodes() {
        // Arrange
        String fichier = ENTETE + "\nE-1, HULL | GAT |HULL ,COURTE,NORO,ISOL||COH,2025-03-14,\nE-2,HULL,LONGUE,,,2025-01-06,2025-02-20\n";

        // Act
        List<LigneEclosionReprise> lignes = LectureEclosionsReprises.lire(fichier, GABARIT, PORTEE);

        // Assert
        assertThat(lignes).containsExactly(new LigneEclosionReprise.Lue(2, "E-1", CODES, PERIODE),
                new LigneEclosionReprise.Lue(3, "E-2", new LigneEclosionReprise.Codes(List.of("HULL"), "LONGUE", Optional.empty(), List.of()),
                        new LigneEclosionReprise.Periode(LocalDate.parse("2025-01-06"), Optional.of(LocalDate.parse("2025-02-20")))));
    }

    @Test
    void doitLireUneListeEntreGuillemetsQuandLeSeparateurDuFichierEstLaBarre() {
        // Arrange
        DescriptionReprise<ChampEclosionReprise> barre = GABARIT.decrite('|', Map.of(ChampEclosionReprise.NUMERO, "numero",
                ChampEclosionReprise.INSTALLATIONS, "installations", ChampEclosionReprise.CATEGORIE, "categorie",
                ChampEclosionReprise.DEBUT, "debut"), "yyyy-MM-dd");

        // Act
        List<LigneEclosionReprise> lignes = LectureEclosionsReprises.lire("numero|installations|categorie|debut\nE-3|\"HULL|GAT\"|COURTE|2025-03-14",
                barre, PORTEE);

        // Assert
        assertThat(lignes).containsExactly(new LigneEclosionReprise.Lue(2, "E-3", new LigneEclosionReprise.Codes(List.of("HULL", "GAT"),
                "COURTE", Optional.empty(), List.of()), PERIODE));
    }

    /** R-1 : premier défaut de la ligne, dans l'ordre des contrôles. */
    @ParameterizedTest
    @CsvSource(delimiter = ';', value = {
        ",HULL,COURTE,,,2025-03-14, ; integration.reprise.valeur-manquante",
        "E-1,,COURTE,,,2025-03-14, ; integration.reprise.valeur-manquante",
        "E-1, | ,COURTE,,,2025-03-14, ; integration.reprise.valeur-manquante",
        "E-1,HULL,,,,2025-03-14, ; integration.reprise.valeur-manquante",
        "E-1,HULL,COURTE,,,, ; integration.reprise.valeur-manquante",
        "E-0123456789-0123456789-0123456789,HULL,COURTE,,,2025-03-14, ; integration.reprise.valeur-trop-longue",
        "E-1,HULL,COURTE,,,14/03/2025, ; integration.csv.date-illisible",
        "E-1,HULL,COURTE,,,2025-03-14,20/03/2025 ; integration.csv.date-illisible",
        "E-1,HULL,COURTE,,,2025-03-14,2025-03-13 ; integration.reprise.fin-anterieure"})
    void doitRefuserUneLignePourSonPremierDefaut(String donnees, String code) {
        // Act
        LigneEclosionReprise lue = ligne(donnees);

        // Assert
        assertThat(lue).isEqualTo(new LigneEclosionReprise.Refusee(2, code));
    }

    @Test
    void doitCompterHorsProfondeurUneEclosionClotureeAvantDeuxAns() {
        // Act
        LigneEclosionReprise ancienne = ligne("E-1,HULL,COURTE,,,2024-10-01,2024-12-04");

        // Assert
        assertThat(ancienne).isEqualTo(new LigneEclosionReprise.HorsProfondeur(2));
    }

    @Test
    void doitLireUneEclosionClotureeLeJourMemeDeLaProfondeur() {
        // Act
        LigneEclosionReprise limite = ligne("E-1,HULL,COURTE,,,2024-10-01,2024-12-05");

        // Assert
        assertThat(limite).isInstanceOf(LigneEclosionReprise.Lue.class);
    }

    @Test
    void doitLireUneEclosionOuverteQuelQueSoitSonDebut() {
        // Act
        LigneEclosionReprise ouverte = ligne("E-1,HULL,COURTE,,,2019-01-01,");

        // Assert
        assertThat(ouverte).isEqualTo(new LigneEclosionReprise.Lue(2, "E-1", new LigneEclosionReprise.Codes(List.of("HULL"), "COURTE",
                Optional.empty(), List.of()), new LigneEclosionReprise.Periode(LocalDate.parse("2019-01-01"), Optional.empty())));
    }

    @Test
    void doitLireUnFichierDecritAvecDesDatesEtHeures() {
        // Arrange
        DescriptionReprise<ChampEclosionReprise> decrite = GABARIT.decrite(';', Map.of(ChampEclosionReprise.NUMERO, "no",
                ChampEclosionReprise.INSTALLATIONS, "sites", ChampEclosionReprise.CATEGORIE, "cat", ChampEclosionReprise.AGENT, "germe",
                ChampEclosionReprise.MESURES, "mesures", ChampEclosionReprise.DEBUT, "depuis"), "dd/MM/yyyy HH:mm");

        // Act
        List<LigneEclosionReprise> lignes = LectureEclosionsReprises.lire("cat;no;sites;germe;mesures;depuis\n"
                + "COURTE;E-1;HULL|GAT;NORO;ISOL|COH;14/03/2025 08:30", decrite, PORTEE);

        // Assert
        assertThat(lignes).containsExactly(new LigneEclosionReprise.Lue(2, "E-1", CODES, PERIODE));
    }

    @Test
    void doitExigerLaColonneDeChaqueDonneeObligatoireDesEclosions() {
        // Act
        List<ErreurChamp> refus = assertThatExceptionOfType(ValidationEchouee.class)
                .isThrownBy(() -> GABARIT.decrite(',', Map.of(ChampEclosionReprise.NUMERO, "no"), "yyyy-MM-dd")).actual().erreurs();

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("description.colonnes", "integration.reprise.colonne-requise"));
    }

    @Test
    void doitDecrireLEnteteDuGabaritDesEclosions() {
        // Act
        String entete = GABARIT.entete();

        // Assert
        assertThat(entete).isEqualTo(ENTETE);
    }

    @ParameterizedTest
    @CsvSource({"NUMERO, true, 30", "INSTALLATIONS, true, 300", "CATEGORIE, true, 100", "AGENT, false, 100", "MESURES, false, 1000",
        "DEBUT, true, 30", "CLOTURE, false, 30"})
    void doitBornerEtExigerChaqueDonneeDesEclosions(ChampEclosionReprise champ, boolean estRequis, int longueurMaximale) {
        // Act
        List<Object> bornes = List.of(champ.estRequis(), champ.longueurMaximale());

        // Assert
        assertThat(bornes).containsExactly(estRequis, longueurMaximale);
    }

    @Test
    void doitRefuserUnFichierDEclosionsSansUneColonneDuGabarit() {
        // Act
        List<ErreurChamp> refus = assertThatExceptionOfType(ValidationEchouee.class)
                .isThrownBy(() -> LectureEclosionsReprises.lire("numero,installations,categorie,debut\nE-1,HULL,COURTE,2025-03-14", GABARIT,
                        PORTEE)).actual().erreurs();

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("contenu", "integration.csv.colonne-absente"));
    }

    static Stream<ThrowingCallable> valeursObligatoires() {
        return Stream.of(() -> new LigneEclosionReprise.Lue(2, null, CODES, PERIODE), () -> new LigneEclosionReprise.Lue(2, "E", null, PERIODE),
                () -> new LigneEclosionReprise.Lue(2, "E", CODES, null),
                () -> new LigneEclosionReprise.Codes(null, "C", Optional.empty(), List.of()),
                () -> new LigneEclosionReprise.Codes(List.of(), null, Optional.empty(), List.of()),
                () -> new LigneEclosionReprise.Codes(List.of(), "C", null, List.of()),
                () -> new LigneEclosionReprise.Codes(List.of(), "C", Optional.empty(), null),
                () -> new LigneEclosionReprise.Periode(null, Optional.empty()),
                () -> new LigneEclosionReprise.Periode(AUJOURDHUI, null),
                () -> new LigneEclosionReprise.Refusee(2, null));
    }

    @ParameterizedTest
    @MethodSource("valeursObligatoires")
    void doitRefuserUneValeurObligatoireAbsente(ThrowingCallable construction) {
        // Act & Assert
        assertThatNullPointerException().isThrownBy(construction);
    }
}
