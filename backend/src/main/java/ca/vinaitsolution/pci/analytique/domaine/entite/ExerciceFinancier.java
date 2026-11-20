package ca.vinaitsolution.pci.analytique.domaine.entite;

import ca.vinaitsolution.pci.analytique.domaine.valeur.BornesPeriode;
import ca.vinaitsolution.pci.analytique.domaine.valeur.ExerciceId;
import ca.vinaitsolution.pci.analytique.domaine.valeur.NomExercice;
import ca.vinaitsolution.pci.analytique.domaine.valeur.PeriodeFinanciere;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * Exercice financier du tenant (ST-16 b, règle 11) : périodes numérotées dans l'ordre, chacune non inversée, contiguës (sans trou ni
 * chevauchement), couvrant au plus 366 jours. Toute erreur désigne la première période fautive (CA-8).
 */
public final class ExerciceFinancier {

    public static final String PERIODES_REQUISES = "analytique.exercice.periodes-requises";
    public static final String PERIODE_INVERSEE = "analytique.exercice.periode-inversee";
    public static final String PERIODES_NON_CONTIGUES = "analytique.exercice.periodes-non-contigues";
    public static final String TROP_LONG = "analytique.exercice.trop-long";
    public static final int PERIODES_MAXIMALES = 53;
    private static final long JOURS_MAXIMAUX = 366;

    private final ExerciceId id;
    private final LocataireId locataire;
    private final NomExercice nom;
    private List<BornesPeriode> periodes;

    public ExerciceFinancier(ExerciceId id, LocataireId locataire, NomExercice nom, List<BornesPeriode> periodes) {
        this.id = Objects.requireNonNull(id, "id");
        this.locataire = Objects.requireNonNull(locataire, "locataire");
        this.nom = Objects.requireNonNull(nom, "nom");
        this.periodes = valider(periodes);
    }

    /** Remplace les périodes (correction après génération, ou révision) ; mêmes invariants qu'à la création. */
    public void redefinir(List<BornesPeriode> nouvelles) {
        periodes = valider(nouvelles);
    }

    private static List<BornesPeriode> valider(List<BornesPeriode> periodes) {
        Objects.requireNonNull(periodes, "periodes");
        if (periodes.isEmpty() || periodes.size() > PERIODES_MAXIMALES) {
            throw ValidationEchouee.surLeChamp("periodes", PERIODES_REQUISES);
        }
        for (int rang = 0; rang < periodes.size(); rang++) {
            exigerPeriode(periodes, rang);
        }
        if (new BornesPeriode(periodes.getFirst().debut(), periodes.getLast().fin()).jours() > JOURS_MAXIMAUX) {
            throw ValidationEchouee.surLeChamp("periodes", TROP_LONG);
        }
        return List.copyOf(periodes);
    }

    private static void exigerPeriode(List<BornesPeriode> periodes, int rang) {
        BornesPeriode periode = periodes.get(rang);
        if (periode.estInversee()) {
            throw ValidationEchouee.surLeChamp("periodes[" + rang + "].fin", PERIODE_INVERSEE);
        }
        if (rang > 0 && !periode.suit(periodes.get(rang - 1))) {
            throw ValidationEchouee.surLeChamp("periodes[" + rang + "].debut", PERIODES_NON_CONTIGUES);
        }
    }

    public List<PeriodeFinanciere> periodes() {
        return IntStream.range(0, periodes.size()).mapToObj(rang -> new PeriodeFinanciere(rang + 1, periodes.get(rang))).toList();
    }

    public Optional<PeriodeFinanciere> periode(int numero) {
        return periodes().stream().filter(periode -> periode.numero() == numero).findFirst();
    }

    /** Bornes de l'exercice entier : premier jour de la première période, dernier jour de la dernière. */
    public BornesPeriode bornes() {
        return new BornesPeriode(periodes.getFirst().debut(), periodes.getLast().fin());
    }

    public ExerciceId id() {
        return id;
    }

    public LocataireId locataire() {
        return locataire;
    }

    public NomExercice nom() {
        return nom;
    }
}
