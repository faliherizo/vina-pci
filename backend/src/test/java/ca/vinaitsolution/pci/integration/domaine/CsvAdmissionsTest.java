package ca.vinaitsolution.pci.integration.domaine;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.integration.domaine.service.AnalyseurHl7;
import ca.vinaitsolution.pci.integration.domaine.service.ConversionCsvAdt;
import ca.vinaitsolution.pci.integration.domaine.service.LectureCsv;
import ca.vinaitsolution.pci.integration.domaine.valeur.ChampCsv;
import ca.vinaitsolution.pci.integration.domaine.valeur.DescriptionCsv;
import ca.vinaitsolution.pci.integration.domaine.valeur.LigneLot;
import ca.vinaitsolution.pci.integration.domaine.valeur.MessageAdt;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** CSV d'admissions décrit par le tenant (ST-29 ; ST-33 : type d'admission) : description, lecture RFC 4180, conversion en messages ADT et rejets motivés. */
class CsvAdmissionsTest {

    private static final DescriptionCsv.Formats FORMATS = new DescriptionCsv.Formats("yyyy-MM-dd HH:mm", "yyyy-MM-dd");
    private static final Map<ChampCsv, String> REQUISES = Map.of(ChampCsv.EVENEMENT, "evt", ChampCsv.MOMENT, "quand",
            ChampCsv.DOSSIER, "dossier", ChampCsv.VISITE, "visite");
    private static final Map<ChampCsv, String> COMPLETES = Map.ofEntries(Map.entry(ChampCsv.EVENEMENT, "evt"),
            Map.entry(ChampCsv.MOMENT, "quand"), Map.entry(ChampCsv.DOSSIER, "dossier"), Map.entry(ChampCsv.VISITE, "visite"),
            Map.entry(ChampCsv.NAM, "nam"), Map.entry(ChampCsv.NOM, "nom"), Map.entry(ChampCsv.PRENOM, "prenom"),
            Map.entry(ChampCsv.NAISSANCE, "naissance"), Map.entry(ChampCsv.SEXE, "sexe"), Map.entry(ChampCsv.UNITE, "unite"),
            Map.entry(ChampCsv.TYPE_ADMISSION, "type"), Map.entry(ChampCsv.CONTROLE, "ctrl"));
    private static final String ENTETE = "evt,quand,dossier,visite,nam,nom,prenom,naissance,sexe,unite,type,ctrl";

    private static DescriptionCsv description(Map<ChampCsv, String> colonnes) {
        return new DescriptionCsv(',', colonnes, Map.of("A01", "ADM"), FORMATS);
    }

    private static List<ErreurChamp> erreurs(Runnable action) {
        return assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(action::run).actual().erreurs();
    }

    @Test
    void doitConvertirUneLigneCompleteEnMessageAdtLisibleParLaReception() {
        // Arrange
        String csv = ENTETE + "\nADM,2025-01-10 08:30,D-1,V-1,TREJ50030212,Tremblay,Jeanne,1950-03-02,F,URG,E,C-1\n";

        // Act
        List<LigneLot> lignes = ConversionCsvAdt.convertir(csv, description(COMPLETES));

        // Assert
        assertThat(lignes).singleElement().isInstanceOfSatisfying(LigneLot.Convertie.class, ligne -> {
            assertThat(ligne.message().controle()).isEqualTo("C-1");
            MessageAdt message = (MessageAdt) AnalyseurHl7.analyser(ligne.message().contenu());
            assertThat(message.evenement()).isEqualTo("A01");
            assertThat(message.visite().numero()).isEqualTo("V-1");
            assertThat(message.visite().unite()).contains("URG");
            assertThat(message.visite().moment()).isEqualTo(LocalDateTime.parse("2025-01-10T08:30"));
            assertThat(message.patient().naissance()).contains(LocalDate.parse("1950-03-02"));
            assertThat(message.patient().identifiants()).hasSize(2);
            assertThat(message.patient().sexe()).contains("F");
            assertThat(message.visite().contexte().typeAdmission()).contains("E");
        });
    }

    /** ST-33, R-8 : sans colonne de type d'admission, PV1-4 reste vide ; l'admission n'est jamais tenue pour programmée. */
    @Test
    void doitLaisserLeTypeDAdmissionAbsentSansSaColonne() {
        // Arrange
        String csv = "evt,quand,dossier,visite\nA01,2025-01-12 10:00,D-1,V-1";

        // Act
        List<LigneLot> lignes = ConversionCsvAdt.convertir(csv, description(REQUISES));

        // Assert
        assertThat(lignes).singleElement().isInstanceOfSatisfying(LigneLot.Convertie.class, ligne ->
                assertThat(((MessageAdt) AnalyseurHl7.analyser(ligne.message().contenu())).visite().contexte().typeAdmission()).isEmpty());
    }

    @Test
    void doitDonnerUneEmpreinteStableSansColonneDeControleEtAccepterLeCodeHl7() {
        // Arrange
        String csv = "evt,quand,dossier,visite\nA03,2025-01-12 10:00,D-1,V-1";

        // Act
        List<LigneLot> premiere = ConversionCsvAdt.convertir(csv, description(REQUISES));

        // Assert
        assertThat(premiere).singleElement().isInstanceOfSatisfying(LigneLot.Convertie.class, ligne -> {
            assertThat(ligne.message().controle()).startsWith("CSV-").hasSize(36);
            assertThat(((MessageAdt) AnalyseurHl7.analyser(ligne.message().contenu())).evenement()).isEqualTo("A03");
        });
        assertThat(ConversionCsvAdt.convertir(csv, description(REQUISES))).isEqualTo(premiere);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '#', value = {
        "ADM,2025-01-10 08:30,,V-1,,,,,,,# integration.csv.valeur-manquante",
        "ADM,2025-01-10 08:30,D|1,V-1,,,,,,,# integration.csv.caractere-interdit",
        "SORTIE,2025-01-10 08:30,D-1,V-1,,,,,,,# integration.csv.evenement-inconnu",
        "ADM,10/01/2025,D-1,V-1,,,,,,,# integration.csv.date-illisible",
        "ADM,2025-01-10 08:30,D-1,V-1,,,,1950-13-40,,,# integration.csv.date-illisible",
        "ADM,2025-01-10 08:30,D-1,V-1,,,,,,,,CCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCC# integration.csv.controle-trop-long"})
    void doitRejeterUneLigneFautiveAvecSonMotifEtSonNumero(String ligne, String motif) {
        // Act
        List<LigneLot> lignes = ConversionCsvAdt.convertir(ENTETE + "\n" + ligne, description(COMPLETES));

        // Assert
        assertThat(lignes).containsExactly(new LigneLot.Refusee("ligne-2", motif));
    }

    @Test
    void doitLireUneLignePlusCourteQueLEnTeteSansLesChampsManquants() {
        // Act
        List<LigneLot> lignes = ConversionCsvAdt.convertir(ENTETE + "\nADM,2025-01-10 08:30,D-1,V-1", description(COMPLETES));

        // Assert
        assertThat(lignes).singleElement().isInstanceOf(LigneLot.Convertie.class);
    }

    @Test
    void doitRefuserUnFichierSansLigneOuDontUneColonneDesigneeManque() {
        // Act
        List<List<ErreurChamp>> refus = List.of(erreurs(() -> ConversionCsvAdt.convertir(ENTETE + "\n", description(COMPLETES))),
                erreurs(() -> ConversionCsvAdt.convertir("evt,quand,dossier\nADM,x,D", description(REQUISES))));

        // Assert
        assertThat(refus).containsExactly(List.of(new ErreurChamp("contenu", "integration.lot.vide")),
                List.of(new ErreurChamp("contenu", "integration.csv.colonne-absente")));
    }

    @Test
    void doitAccepterUnFichierDeCinqMilleLignes() {
        // Arrange
        String csv = "evt,quand,dossier,visite\n" + "A01,2025-01-10 08:30,D-1,V-1\n".repeat(5_000);

        // Act
        List<LigneLot> lignes = ConversionCsvAdt.convertir(csv, description(REQUISES));

        // Assert
        assertThat(lignes).hasSize(5_000);
    }

    @Test
    void doitGarderUnControleDeCinquanteCaracteres() {
        // Arrange
        String csv = ENTETE + "\nADM,2025-01-10 08:30,D-1,V-1,,,,,,,," + "C".repeat(50);

        // Act
        List<LigneLot> lignes = ConversionCsvAdt.convertir(csv, description(COMPLETES));

        // Assert
        assertThat(lignes).singleElement().isInstanceOfSatisfying(LigneLot.Convertie.class,
                ligne -> assertThat(ligne.message().controle()).isEqualTo("C".repeat(50)));
    }

    @Test
    void doitLaisserVidesLesChampsPv1NonDecrits() {
        // Arrange
        String csv = "evt,quand,dossier,visite\nA01,2025-01-10 08:30,D-1,V-1";

        // Act
        List<LigneLot> lignes = ConversionCsvAdt.convertir(csv, description(REQUISES));

        // Assert
        assertThat(lignes).singleElement().isInstanceOfSatisfying(LigneLot.Convertie.class,
                ligne -> assertThat(ligne.message().contenu()).contains("\rPV1|1|||").doesNotContain("null"));
    }

    @Test
    void doitRefuserUnFichierDePlusDeCinqMilleLignes() {
        // Arrange
        String csv = "evt,quand,dossier,visite\n" + "A01,2025-01-10 08:30,D-1,V-1\n".repeat(5_001);

        // Act
        List<ErreurChamp> refus = erreurs(() -> ConversionCsvAdt.convertir(csv, description(REQUISES)));

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("contenu", "integration.lot.trop-volumineux"));
    }

    @Test
    void doitLireLesGuillemetsLesFinsDeLigneEtLaMarqueDOrdreDOctets() {
        // Arrange
        String texte = "﻿a;b\r\n\"x;1\";\"dit \"\"oui\"\"\"\r\n\r\n\"sur\ndeux\";z";

        // Act
        List<List<String>> lignes = LectureCsv.lire(texte, ';');

        // Assert
        assertThat(lignes).containsExactly(List.of("a", "b"), List.of("x;1", "dit \"oui\""), List.of("sur\ndeux", "z"));
    }

    @Test
    void doitGarderUnGuillemetInterieurEtFermerUnChampEnFinDeTexte() {
        // Act
        List<List<String>> lignes = LectureCsv.lire("pouce 12\";\"fin\"", ';');

        // Assert
        assertThat(lignes).containsExactly(List.of("pouce 12\"", "fin"));
    }

    @Test
    void doitLireUnTexteVideSansLigne() {
        // Act
        List<List<String>> lignes = LectureCsv.lire("", ',');

        // Assert
        assertThat(lignes).isEmpty();
    }

    @Test
    void doitRendreToutesLesErreursDUneDescriptionInvalide() {
        // Act
        List<ErreurChamp> refus = erreurs(() -> new DescriptionCsv('#', Map.of(ChampCsv.EVENEMENT, " "), Map.of("Z99", "x"),
                new DescriptionCsv.Formats("yyyy-MM-dd {", " ")));

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("description.separateur", "integration.csv.separateur-invalide"),
                new ErreurChamp("description.colonnes", "integration.csv.colonne-requise"),
                new ErreurChamp("description.evenements", "integration.csv.evenement-invalide"),
                new ErreurChamp("description.formatMoment", "integration.csv.format-invalide"),
                new ErreurChamp("description.formatNaissance", "integration.csv.format-invalide"));
    }

    @Test
    void doitRefuserUnFormatAbsent() {
        // Act
        List<ErreurChamp> refus = erreurs(() -> new DescriptionCsv(',', REQUISES, Map.of(), new DescriptionCsv.Formats(null, "yyyy")));

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("description.formatMoment", "integration.csv.format-invalide"));
    }

    @Test
    void doitRapprocherLesValeursDuFichierDesEvenementsHl7() {
        // Arrange
        DescriptionCsv description = description(REQUISES);

        // Act
        Optional<String> admission = description.evenement("ADM");

        // Assert
        assertThat(admission).contains("A01");
        assertThat(description.evenement("A02")).contains("A02");
        assertThat(description.evenement("INCONNU")).isEmpty();
        assertThat(description.colonne(ChampCsv.NAM)).isEmpty();
        assertThat(ChampCsv.NAM.estRequis()).isFalse();
    }
}
