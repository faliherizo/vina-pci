package ca.vinaitsolution.pci.referentiel.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.referentiel.domaine.exception.DateEffetInvalide;
import ca.vinaitsolution.pci.referentiel.domaine.exception.ValeurRetiree;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CatalogueId;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CodeValeur;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CorrespondanceId;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.Libelles;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.OrdreAffichage;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.PeriodeEffet;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.ValeurCatalogueId;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Valeur d'un catalogue. Invariants : jamais supprimée (les résultats calculés la référencent), retirée une seule fois et
 * jamais avant son entrée en vigueur ; seule une valeur en vigueur peut devenir la cible d'une correspondance.
 */
public final class ValeurCatalogue {

    public static final String CIBLE_INVALIDE = "referentiel.correspondance.cible-invalide";

    /** Ce qui se modifie sans changer l'identité de la valeur : libellés et rang d'affichage. */
    public record Presentation(Libelles libelles, OrdreAffichage ordre) {

        public Presentation {
            Objects.requireNonNull(libelles, "libelles");
            Objects.requireNonNull(ordre, "ordre");
        }
    }

    /** Ce qui ne change jamais : la valeur, son tenant, son catalogue et son code. */
    public record Identite(ValeurCatalogueId id, LocataireId locataire, CatalogueId catalogue, CodeValeur code) {

        public Identite {
            Objects.requireNonNull(id, "id");
            Objects.requireNonNull(locataire, "locataire");
            Objects.requireNonNull(catalogue, "catalogue");
            Objects.requireNonNull(code, "code");
        }
    }

    private final Identite identite;
    private Presentation presentation;
    private PeriodeEffet periode;

    public ValeurCatalogue(Identite identite, Presentation presentation, PeriodeEffet periode) {
        this.identite = Objects.requireNonNull(identite, "identite");
        this.presentation = Objects.requireNonNull(presentation, "presentation");
        this.periode = Objects.requireNonNull(periode, "periode");
    }

    public void modifier(Presentation nouvelle) {
        presentation = Objects.requireNonNull(nouvelle, "nouvelle");
    }

    public void retirer(LocalDate date) {
        if (periode.estClose()) {
            throw new ValeurRetiree();
        }
        if (date.isBefore(periode.effetDu())) {
            throw new DateEffetInvalide();
        }
        periode = periode.closeLe(date);
    }

    /** @throws ValidationEchouee sur {@code valeurId} si la valeur est d'un autre catalogue ou n'est pas en vigueur ce jour-là */
    public Correspondance correspondre(CorrespondanceId correspondance, CatalogueId catalogueAttendu,
                                       Correspondance.Origine origine, LocalDate effetDu) {
        if (!appartientA(catalogueAttendu) || !periode.estEnVigueurLe(effetDu)) {
            throw ValidationEchouee.surLeChamp("valeurId", CIBLE_INVALIDE);
        }
        return new Correspondance(new Correspondance.Identite(correspondance, identite.locataire(), identite.catalogue()),
                origine, identite.id(), PeriodeEffet.ouverteLe(effetDu));
    }

    public boolean appartientA(CatalogueId autre) {
        return identite.catalogue().equals(autre);
    }

    public Identite identite() {
        return identite;
    }

    public ValeurCatalogueId id() {
        return identite.id();
    }

    public LocataireId locataire() {
        return identite.locataire();
    }

    public Presentation presentation() {
        return presentation;
    }

    public PeriodeEffet periode() {
        return periode;
    }
}
