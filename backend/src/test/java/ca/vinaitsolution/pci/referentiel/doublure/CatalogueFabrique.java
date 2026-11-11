package ca.vinaitsolution.pci.referentiel.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.referentiel.domaine.entite.Catalogue;
import ca.vinaitsolution.pci.referentiel.domaine.entite.Correspondance;
import ca.vinaitsolution.pci.referentiel.domaine.entite.ValeurCatalogue;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CatalogueId;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CodeCatalogue;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CodeSource;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CodeValeur;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CorrespondanceId;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.Libelles;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.OrdreAffichage;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.SystemeSource;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.ValeurCatalogueId;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

/** Données de test des catalogues (MT-04) : valeurs et correspondances en vigueur depuis {@link #DEBUT}. */
public final class CatalogueFabrique {

    public static final LocalDate DEBUT = LocalDate.parse("2020-01-01");

    private CatalogueFabrique() {
    }

    public static Catalogue catalogue(LocataireId locataire, String code) {
        return new Catalogue(new CatalogueId(UUID.randomUUID()), locataire, new CodeCatalogue(code), libelles(code));
    }

    public static ValeurCatalogue valeur(Catalogue catalogue, String code) {
        return catalogue.ajouterValeur(new ValeurCatalogueId(UUID.randomUUID()), new CodeValeur(code),
                presentation(code, 0), DEBUT);
    }

    public static ValeurCatalogue.Presentation presentation(String libelle, int ordre) {
        return new ValeurCatalogue.Presentation(libelles(libelle), new OrdreAffichage(ordre));
    }

    public static Correspondance.Origine origine(String systeme, String code) {
        return new Correspondance.Origine(new SystemeSource(systeme), new CodeSource(code));
    }

    public static Correspondance correspondance(ValeurCatalogue cible, Correspondance.Origine origine) {
        return cible.correspondre(new CorrespondanceId(UUID.randomUUID()), cible.identite().catalogue(), origine, DEBUT);
    }

    public static Libelles libelles(String francais) {
        return new Libelles(Map.of("fr-CA", francais));
    }
}
