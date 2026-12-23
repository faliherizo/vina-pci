package ca.vinaitsolution.pci.integration.domaine;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.integration.domaine.entite.Reprise;
import ca.vinaitsolution.pci.integration.domaine.service.GabaritReprise;
import ca.vinaitsolution.pci.integration.domaine.service.LecturePortagesRepris;
import ca.vinaitsolution.pci.integration.domaine.valeur.PorteeReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.BilanReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.ChampPortageRepris;
import ca.vinaitsolution.pci.integration.domaine.valeur.DescriptionReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.ComplementsRepris;
import ca.vinaitsolution.pci.integration.domaine.valeur.IdentiteReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.OrigineReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.IssueLigneReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.LignePortageRepris;
import ca.vinaitsolution.pci.integration.domaine.valeur.NatureReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.RepriseId;
import ca.vinaitsolution.pci.integration.domaine.valeur.VolumesReprise;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.tuple;

/** Reprise des portages du système maison (ST-47) : description, gabarit, lecture des lignes (R-1, R-2, CA-7) et rapport (CA-5). */
class ReprisePortagesDomaineTest {

    private static final LocalDate AUJOURDHUI = LocalDate.parse("2026-12-05");
    private static final PorteeReprise PORTEE = PorteeReprise.de(Optional.empty(), List.of(), AUJOURDHUI);
    private static final String ENTETE = "identifiant,agent,debut,fin,motif_fin";
    private static final DescriptionReprise<ChampPortageRepris> GABARIT = DescriptionReprise.GABARIT_PORTAGES;
    private static final Map<ChampPortageRepris, String> REQUISES = Map.of(ChampPortageRepris.IDENTIFIANT, "id",
            ChampPortageRepris.AGENT, "agent", ChampPortageRepris.DEBUT, "debut");
    private static final Map<ChampPortageRepris, String> AVEC_ORIGINE = Map.of(ChampPortageRepris.IDENTIFIANT, "id",
            ChampPortageRepris.AGENT, "agent", ChampPortageRepris.DEBUT, "debut", ChampPortageRepris.NOTES, "notes",
            ChampPortageRepris.PRELEVEMENT, "preleve", ChampPortageRepris.RESULTAT, "resultat");
    private static final Map<ChampPortageRepris, String> AVEC_IDENTITE = Map.of(ChampPortageRepris.IDENTIFIANT, "id",
            ChampPortageRepris.AGENT, "agent", ChampPortageRepris.DEBUT, "debut", ChampPortageRepris.NOM, "nom",
            ChampPortageRepris.PRENOM, "prenom", ChampPortageRepris.NAISSANCE, "naissance");

    private static List<ErreurChamp> erreurs(Runnable action) {
        return assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(action::run).actual().erreurs();
    }

    private static LignePortageRepris ligne(String donnees) {
        return LecturePortagesRepris.lire(ENTETE + "\n" + donnees + "\n", GABARIT, PORTEE).getFirst();
    }

    @Test
    void doitPublierUnGabaritQuiSeRelitSansRejet() {
        // Act
        List<LignePortageRepris> lignes = LecturePortagesRepris.lire(GabaritReprise.portages(), GABARIT, PORTEE);

        // Assert
        assertThat(GabaritReprise.portages()).startsWith(ENTETE + "\r\n").contains("FICTIF-0001");
        assertThat(lignes).hasSize(2).allMatch(LignePortageRepris.Lue.class::isInstance);
    }

    @Test
    void doitLireUnPortageActifEtUnPortageLeveDansLaProfondeur() {
        // Arrange
        String fichier = ENTETE + "\nD-1, SARM ,2025-03-14,,\nD-2,ERV,2025-01-06,2025-06-30,NEG\n";

        // Act
        List<LignePortageRepris> lignes = LecturePortagesRepris.lire(fichier, GABARIT, PORTEE);

        // Assert
        assertThat(lignes.getFirst()).isEqualTo(new LignePortageRepris.Lue(2, "D-1", "SARM", LocalDate.parse("2025-03-14"),
                Optional.empty(), ComplementsRepris.AUCUN));
        assertThat(lignes.get(1)).isEqualTo(new LignePortageRepris.Lue(3, "D-2", "ERV", LocalDate.parse("2025-01-06"),
                Optional.of(new LignePortageRepris.Levee(LocalDate.parse("2025-06-30"), "NEG")), ComplementsRepris.AUCUN));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "D-1,,2025-03-14,,                  | integration.reprise.valeur-manquante",
        "D-1,SARM,14/03/2025,,              | integration.csv.date-illisible",
        "D-1,SARM,2025-03-14,30/06/2025,NEG | integration.csv.date-illisible",
        "D-1,SARM,2025-03-14,2025-06-30,    | integration.reprise.levee-incomplete",
        "D-1,SARM,2025-03-14,,NEG           | integration.reprise.levee-incomplete",
        "D-1,SARM,2025-03-14,2025-03-13,NEG | integration.reprise.fin-anterieure",
        "D-1,SARM                           | integration.reprise.valeur-manquante"})
    void doitRefuserUneLigneFautiveAvecSonMotif(String donnees, String motif) {
        // Act
        LignePortageRepris lue = ligne(donnees);

        // Assert
        assertThat(lue).isEqualTo(new LignePortageRepris.Refusee(2, motif));
    }

    /** Bornes des champs (API4) : 64 pour un identifiant, 100 pour un code de la source, 30 pour une date. */
    @ParameterizedTest
    @CsvSource({"65, 4, 10, 4", "64, 101, 10, 4", "64, 4, 31, 4", "64, 4, 10, 101"})
    void doitRefuserUneValeurPlusLongueQueSonChamp(int identifiant, int agent, int debut, int motif) {
        // Arrange
        String donnees = String.join(",", "I".repeat(identifiant), "A".repeat(agent), "2025-03-14" + "x".repeat(debut - 10),
                "2025-06-30", "M".repeat(motif));

        // Act
        LignePortageRepris lue = ligne(donnees);

        // Assert
        assertThat(lue).isEqualTo(new LignePortageRepris.Refusee(2, "integration.reprise.valeur-trop-longue"));
    }

    @Test
    void doitAccepterDesValeursALeurLongueurMaximale() {
        // Act
        LignePortageRepris lue = ligne(String.join(",", "I".repeat(64), "A".repeat(100), "2025-03-14", "2025-06-30", "M".repeat(100)));

        // Assert
        assertThat(lue).isInstanceOf(LignePortageRepris.Lue.class);
    }

    @Test
    void doitTenirHorsProfondeurUnPortageLeveDepuisPlusDeDeuxAns() {
        // Act
        LignePortageRepris ancien = ligne("D-1,SARM,2020-01-01,2024-12-04,NEG");

        // Assert
        assertThat(ancien).isEqualTo(new LignePortageRepris.HorsProfondeur(2));
        assertThat(ligne("D-1,SARM,2020-01-01,2024-12-05,NEG")).isInstanceOf(LignePortageRepris.Lue.class);
    }

    @Test
    void doitLireUnFichierDecritSansColonneDeLevee() {
        // Arrange
        DescriptionReprise<ChampPortageRepris> decrite = new DescriptionReprise<>(ChampPortageRepris.class, ';', REQUISES, "dd/MM/yyyy");

        // Act
        List<LignePortageRepris> lignes = LecturePortagesRepris.lire("agent;id;debut\nSARM;D-9;14/03/2025", decrite, PORTEE);

        // Assert
        assertThat(lignes).singleElement().isEqualTo(new LignePortageRepris.Lue(2, "D-9", "SARM", LocalDate.parse("2025-03-14"),
                Optional.empty(), ComplementsRepris.AUCUN));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "identifiant,agent,debut,fin,motif_fin | integration.reprise.vide",
        "identifiant,agent,debut\\nD-1,SARM,2025-03-14 | integration.csv.colonne-absente"})
    void doitRefuserUnFichierVideOuSansUneColonneDecrite(String fichier, String code) {
        // Act
        List<ErreurChamp> refus = erreurs(() -> LecturePortagesRepris.lire(fichier.replace("\\n", "\n"), GABARIT, PORTEE));

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("contenu", code));
    }

    @Test
    void doitAccepterUnFichierDeCinqMilleLignes() {
        // Arrange
        String limite = ENTETE + "\n" + "D-1,SARM,2025-03-14,,\n".repeat(LecturePortagesRepris.MAXIMUM);

        // Act
        List<LignePortageRepris> lignes = LecturePortagesRepris.lire(limite, GABARIT, PORTEE);

        // Assert
        assertThat(lignes).hasSize(LecturePortagesRepris.MAXIMUM);
    }

    @Test
    void doitAccepterUnFichierDeLaTailleMaximaleExacte() {
        // Arrange
        String donnees = ENTETE + "\nD-1,SARM,2025-03-14,,\n";
        String limite = donnees + "\n".repeat(LecturePortagesRepris.CARACTERES_MAXIMUM - donnees.length());

        // Act
        List<LignePortageRepris> lignes = LecturePortagesRepris.lire(limite, GABARIT, PORTEE);

        // Assert
        assertThat(lignes).hasSize(1);
    }

    @Test
    void doitRefuserUnFichierTropVolumineux() {
        // Arrange
        String trop = ENTETE + "\n" + "D-1,SARM,2025-03-14,,\n".repeat(LecturePortagesRepris.MAXIMUM + 1);

        // Act
        List<ErreurChamp> refus = erreurs(() -> LecturePortagesRepris.lire(trop, GABARIT, PORTEE));

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("contenu", "integration.reprise.trop-volumineux"));
    }

    @Test
    void doitRefuserUnFichierTropGrosAvantDeLAnalyser() {
        // Arrange
        String trop = ENTETE + "\n" + "x".repeat(LecturePortagesRepris.CARACTERES_MAXIMUM);

        // Act
        List<ErreurChamp> refus = erreurs(() -> LecturePortagesRepris.lire(trop, GABARIT, PORTEE));

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("contenu", "integration.reprise.trop-volumineux"));
    }

    @Test
    void doitRendreToutesLesErreursDUneDescriptionInvalide() {
        // Act
        List<ErreurChamp> refus = erreurs(() -> new DescriptionReprise<>(ChampPortageRepris.class, '#', Map.of(ChampPortageRepris.IDENTIFIANT, "  "), "yyyy-MM-dd{"));

        // Assert
        assertThat(refus).extracting(ErreurChamp::champ, ErreurChamp::code).containsExactly(
                tuple("description.separateur", "integration.csv.separateur-invalide"),
                tuple("description.colonnes", "integration.reprise.colonne-requise"),
                tuple("description.formatDate", "integration.csv.format-invalide"));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {" "})
    void doitRefuserUnFormatDeDateAbsent(String format) {
        // Act
        List<ErreurChamp> refus = erreurs(() -> new DescriptionReprise<>(ChampPortageRepris.class, ',', REQUISES, format));

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("description.formatDate", "integration.csv.format-invalide"));
    }

    @Test
    void doitDecrireLeGabaritEtSesColonnes() {
        // Act
        String entete = GABARIT.entete();

        // Assert
        assertThat(entete).isEqualTo(ENTETE);
        assertThat(GABARIT.colonne(ChampPortageRepris.MOTIF_FIN)).contains("motif_fin");
        assertThat(new DescriptionReprise<>(ChampPortageRepris.class, '|', REQUISES, "yyyy-MM-dd").colonne(ChampPortageRepris.FIN)).isEmpty();
        assertThat(GABARIT.formatDates().format(LocalDate.parse("2025-03-14"))).isEqualTo("2025-03-14");
        assertThat(ChampPortageRepris.FIN.estRequis()).isFalse();
    }

    @Test
    void doitMasquerLIdentifiantDUneLigneLue() {
        // Arrange
        LignePortageRepris.Lue lue = new LignePortageRepris.Lue(4, "NAM-SECRET", "SARM", AUJOURDHUI, Optional.empty(), ComplementsRepris.AUCUN);

        // Act
        String texte = lue.toString();

        // Assert
        assertThat(texte).isEqualTo("Lue[numero=4, identifiant=***]").doesNotContain("NAM-SECRET");
    }

    @Test
    void doitDresserLeBilanDesIssuesAvecLesLignesRejeteesTrieesParNumero() {
        // Arrange
        List<IssueLigneReprise> issues = List.of(IssueLigneReprise.rejetee(7, "integration.reprise.patient-introuvable"),
                IssueLigneReprise.de(2, IssueLigneReprise.Sort.REPRISE), IssueLigneReprise.de(3, IssueLigneReprise.Sort.DOUBLON),
                IssueLigneReprise.de(4, IssueLigneReprise.Sort.HORS_PROFONDEUR), IssueLigneReprise.rejetee(5, "integration.csv.date-illisible"));

        // Act
        BilanReprise bilan = BilanReprise.de(issues);

        // Assert
        assertThat(bilan.volumes()).isEqualTo(new VolumesReprise(1, 1, 1, 2));
        assertThat(bilan.volumes().lues()).isEqualTo(5);
        assertThat(bilan.volumes().tauxRejet()).isEqualByComparingTo(new BigDecimal("40"));
        assertThat(bilan.rejets()).extracting(BilanReprise.LigneRejetee::ligne).containsExactly(5, 7);
    }

    @Test
    void doitRendreUnTauxNulPourUnBilanVide() {
        // Act
        BilanReprise vide = BilanReprise.de(List.of());

        // Assert
        assertThat(vide.volumes().tauxRejet()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(vide.volumes().tauxRejet().scale()).isEqualTo(2);
    }

    @Test
    void doitRefuserUnBilanDontLesVolumesContredisentLesRejets() {
        // Arrange
        VolumesReprise volumes = new VolumesReprise(0, 0, 0, 1);

        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> new BilanReprise(volumes, List.of()));
    }

    @Test
    void doitPorterLaNatureLeChargementEtLeBilanDUneReprise() {
        // Arrange
        RepriseId id = new RepriseId(UUID.randomUUID());
        Reprise.Chargement chargement = new Reprise.Chargement(Instant.parse("2026-12-05T10:00:00Z"), new Acteur("pilote-1"));

        // Act
        Reprise reprise = new Reprise(id, new LocataireId(UUID.randomUUID()), NatureReprise.PORTAGE, chargement, PORTEE,
                BilanReprise.de(List.of()));

        // Assert
        assertThat(reprise.id()).isEqualTo(id);
        assertThat(reprise.chargement().par()).isEqualTo(new Acteur("pilote-1"));
        assertThat(reprise.nature()).isEqualTo(NatureReprise.PORTAGE);
        assertThat(reprise.portee()).isEqualTo(PORTEE);
    }

    /** ST-52, CA-2 : avec une date saisie, un portage levé après elle est repris, avant elle hors portée. */
    @Test
    void doitReprendreDepuisLaDateSaisie() {
        // Arrange
        PorteeReprise depuis2011 = PorteeReprise.de(Optional.of(LocalDate.parse("2011-01-01")), List.of(), AUJOURDHUI);
        String fichier = ENTETE + "\nD-1,SARM,2012-01-01,2013-01-01,NEG\nD-2,SARM,2009-01-01,2010-06-01,NEG\n";

        // Act
        List<LignePortageRepris> lignes = LecturePortagesRepris.lire(fichier, GABARIT, depuis2011);

        // Assert
        assertThat(lignes).hasExactlyElementsOfTypes(LignePortageRepris.Lue.class, LignePortageRepris.HorsProfondeur.class);
    }

    /** ST-52, CA-4 : un portage dont l'agent n'est pas listé est hors portée ; casse et blancs ignorés. */
    @Test
    void doitEcarterUnAgentNonRetenu() {
        // Arrange
        PorteeReprise bmr = PorteeReprise.de(Optional.empty(), List.of(" sarm ", "ERV"), AUJOURDHUI);
        String fichier = ENTETE + "\nD-1,SARM,2025-03-14,,\nD-2,CDIFF,2025-03-14,,\nD-3,erv,2025-03-14,,\n";

        // Act
        List<LignePortageRepris> lignes = LecturePortagesRepris.lire(fichier, GABARIT, bmr);

        // Assert
        assertThat(lignes).hasExactlyElementsOfTypes(LignePortageRepris.Lue.class, LignePortageRepris.HorsProfondeur.class,
                LignePortageRepris.Lue.class);
    }

    /** ST-53, CA-1 : nom, prénom et naissance désignés par le pilote sont lus ; la naissance suit le format du fichier. */
    @Test
    void doitLireLIdentiteDesignee() {
        // Arrange
        DescriptionReprise<ChampPortageRepris> decrite = GABARIT.decrite(';', AVEC_IDENTITE, "dd/MM/yyyy");

        // Act
        List<LignePortageRepris> lignes = LecturePortagesRepris.lire(
                "id;agent;debut;nom;prenom;naissance\nD-9;SARM;14/03/2025;Tremblay;Lise;02/05/1950\nD-8;SARM;14/03/2025;;;\n", decrite, PORTEE);

        // Assert
        assertThat(lignes).containsExactly(
                new LignePortageRepris.Lue(2, "D-9", "SARM", LocalDate.parse("2025-03-14"), Optional.empty(),
                        new ComplementsRepris(Optional.of(new IdentiteReprise("Tremblay", "Lise", LocalDate.parse("1950-05-02"))), OrigineReprise.AUCUNE)),
                new LignePortageRepris.Lue(3, "D-8", "SARM", LocalDate.parse("2025-03-14"), Optional.empty(), ComplementsRepris.AUCUN));
    }

    /** ST-53, CA-3 et CA-4 : identité partielle ou naissance illisible → ligne rejetée avec son motif. */
    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "D-9;SARM;14/03/2025;Tremblay;;           | integration.reprise.identite-incomplete",
        "D-9;SARM;14/03/2025;Tremblay;Lise;       | integration.reprise.identite-incomplete",
        "D-9;SARM;14/03/2025;;;02/05/1950         | integration.reprise.identite-incomplete",
        "D-9;SARM;14/03/2025;Tremblay;Lise;1950-13-40 | integration.csv.date-illisible",
        "D-9;SARM;99/99/2025;Tremblay;Lise;02/05/1950 | integration.csv.date-illisible"})
    void doitRefuserUneIdentitePartielleOuUneNaissanceIllisible(String donnees, String motif) {
        // Arrange
        DescriptionReprise<ChampPortageRepris> decrite = GABARIT.decrite(';', AVEC_IDENTITE, "dd/MM/yyyy");

        // Act
        List<LignePortageRepris> lignes = LecturePortagesRepris.lire("id;agent;debut;nom;prenom;naissance\n" + donnees.strip() + "\n",
                decrite, PORTEE);

        // Assert
        assertThat(lignes).singleElement().isEqualTo(new LignePortageRepris.Refusee(2, motif));
    }

    /** ST-53, CA-1 : la naissance au format ISO est acceptée quel que soit le format des dates du fichier. */
    @Test
    void doitAccepterUneNaissanceIso() {
        // Arrange
        DescriptionReprise<ChampPortageRepris> decrite = GABARIT.decrite(';', AVEC_IDENTITE, "dd/MM/yyyy");

        // Act
        List<LignePortageRepris> lignes = LecturePortagesRepris.lire(
                "id;agent;debut;nom;prenom;naissance\nD-9;SARM;14/03/2025;Tremblay;Lise;1950-05-02\n", decrite, PORTEE);

        // Assert
        assertThat(lignes).singleElement().extracting(ligne -> ((LignePortageRepris.Lue) ligne).complements().identite())
                .isEqualTo(Optional.of(new IdentiteReprise("Tremblay", "Lise", LocalDate.parse("1950-05-02"))));
    }

    /** ST-53, CA-7 : aucune valeur d'identification dans un toString(). */
    @Test
    void doitTaireLIdentite() {
        // Arrange
        IdentiteReprise identite = new IdentiteReprise("Tremblay", "Lise", LocalDate.parse("1950-05-02"));
        LignePortageRepris.Lue lue = new LignePortageRepris.Lue(4, "NAM-SECRET", "SARM", AUJOURDHUI, Optional.empty(),
                new ComplementsRepris(Optional.of(identite), OrigineReprise.AUCUNE));

        // Act
        String texte = lue.toString();

        // Assert
        assertThat(texte).doesNotContain("Tremblay", "Lise", "1950", "NAM-SECRET");
        assertThat(identite).hasToString("IdentiteReprise[***]");
    }

    private static List<LignePortageRepris> lireAvecOrigine(String donnees) {
        DescriptionReprise<ChampPortageRepris> decrite = GABARIT.decrite(',', AVEC_ORIGINE, "yyyy-MM-dd");
        return LecturePortagesRepris.lire("id,agent,debut,notes,preleve,resultat\n" + donnees + "\n", decrite, PORTEE);
    }

    /** ST-54, CA-1 : notes (sur plusieurs lignes, entre guillemets) et prélèvement d'origine désignés sont lus. */
    @Test
    void doitLireLOrigineDesignee() {
        // Act
        List<LignePortageRepris> lignes = lireAvecOrigine("D-1,SARM,2025-03-14,\"Porteur connu.\r\nSuivi\tannuel\",2025-03-10,POSITIF\n"
                + "D-2,SARM,2025-03-14,Notes seules,,");

        // Assert
        assertThat(lignes).extracting(ligne -> ((LignePortageRepris.Lue) ligne).complements().origine()).containsExactly(
                new OrigineReprise(Optional.of("Porteur connu.\r\nSuivi\tannuel"),
                        Optional.of(new OrigineReprise.Prelevement(LocalDate.parse("2025-03-10"), "POSITIF"))),
                new OrigineReprise(Optional.of("Notes seules"), Optional.empty()));
    }

    /** ST-54, CA-2 : caractère de contrôle, prélèvement incomplet ou illisible, notes trop longues → ligne rejetée avec son motif. */
    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "D-1,SARM,2025-03-14,a\u0007b,,          | integration.reprise.notes-invalides",
        "D-1,SARM,2025-03-14,,2025-03-10,         | integration.reprise.prelevement-incomplet",
        "D-1,SARM,2025-03-14,,,POSITIF            | integration.reprise.prelevement-incomplet",
        "D-1,SARM,2025-03-14,,10/03/2025,POSITIF  | integration.csv.date-illisible"})
    void doitRefuserUneOrigineInvalide(String donnees, String motif) {
        // Act
        List<LignePortageRepris> lignes = lireAvecOrigine(donnees.strip());

        // Assert
        assertThat(lignes).singleElement().isEqualTo(new LignePortageRepris.Refusee(2, motif));
    }

    /** ST-54, CA-2 : 4 000 caractères de notes sont admis, 4 001 refusés. */
    @Test
    void doitBornerLesNotesA4000Caracteres() {
        // Act
        List<LignePortageRepris> lignes = lireAvecOrigine("D-1,SARM,2025-03-14," + "n".repeat(4000) + ",,\nD-1,SARM,2025-03-14,"
                + "n".repeat(4001) + ",,");

        // Assert
        assertThat(lignes).hasExactlyElementsOfTypes(LignePortageRepris.Lue.class, LignePortageRepris.Refusee.class);
        assertThat(lignes.get(1)).isEqualTo(new LignePortageRepris.Refusee(3, "integration.reprise.valeur-trop-longue"));
    }

    /** ST-54, CA-6 : aucune note ni résultat dans un toString(). */
    @Test
    void doitTaireLOrigine() {
        // Arrange
        OrigineReprise origine = new OrigineReprise(Optional.of("Note confidentielle"),
                Optional.of(new OrigineReprise.Prelevement(LocalDate.parse("2025-03-10"), "POSITIF")));

        // Act
        String texte = origine + " " + origine.prelevement().orElseThrow() + " " + new ComplementsRepris(Optional.empty(), origine);

        // Assert
        assertThat(texte).doesNotContain("confidentielle", "POSITIF", "2025");
    }
}
