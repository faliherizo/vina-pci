package ca.vinaitsolution.pci.referentiel.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.referentiel.application.vue.CatalogueVue;
import ca.vinaitsolution.pci.referentiel.application.vue.CorrespondanceVue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;
import ca.vinaitsolution.pci.referentiel.domaine.entite.Catalogue;
import ca.vinaitsolution.pci.referentiel.domaine.entite.Correspondance;
import ca.vinaitsolution.pci.referentiel.domaine.entite.ValeurCatalogue;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CatalogueId;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CodeCatalogue;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CodeSource;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CodeValeur;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CorrespondanceId;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.Disponibilite;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.Libelles;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.OrdreAffichage;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.PeriodeEffet;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.SystemeSource;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.ValeurCatalogueId;
import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.depot.CorrespondanceDepot;
import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.jpa.CatalogueJpa;
import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.jpa.CorrespondanceJpa;
import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.jpa.ValeurCatalogueJpa;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

/**
 * Agrégats et vues des catalogues ↔ entités JPA ; les libellés passent par Jackson. « En vigueur » s'évalue par le domaine au jour
 * donné : dans la période d'effet et, pour une valeur, non suspendue (MT-04 bis, règle 5).
 */
@Component
public class CatalogueMappeur {

    private static final TypeReference<Map<String, String>> LIBELLES = new TypeReference<>() {
    };

    private final JsonMapper json;

    public CatalogueMappeur(JsonMapper json) {
        this.json = json;
    }

    public String libelles(Libelles libelles) {
        return json.writeValueAsString(libelles.parLangue());
    }

    public CatalogueJpa jpa(Catalogue catalogue) {
        return new CatalogueJpa(new CatalogueJpa.Cle(catalogue.locataire().valeur(), catalogue.id().valeur()), catalogue.code().valeur(),
                libelles(catalogue.libelles()));
    }

    public ValeurCatalogueJpa jpa(ValeurCatalogue valeur) {
        return new ValeurCatalogueJpa(new ValeurCatalogueJpa.Identite(new CatalogueJpa.Cle(valeur.locataire().valeur(),
                valeur.id().valeur()), valeur.identite().catalogue().valeur(), valeur.identite().code().valeur(),
                valeur.periode().effetDu()), etat(valeur));
    }

    public ValeurCatalogueJpa.Etat etat(ValeurCatalogue valeur) {
        return new ValeurCatalogueJpa.Etat(libelles(valeur.presentation().libelles()), valeur.presentation().ordre().valeur(),
                valeur.periode().effetAu().orElse(null), valeur.estSuspendue());
    }

    public static CorrespondanceJpa jpa(Correspondance correspondance) {
        return new CorrespondanceJpa(new CatalogueJpa.Cle(correspondance.locataire().valeur(), correspondance.id().valeur()),
                new CorrespondanceJpa.Lien(correspondance.identite().catalogue().valeur(), correspondance.origine().systeme().valeur(),
                        correspondance.origine().code().valeur(), correspondance.cible().valeur()),
                correspondance.periode().effetDu(), correspondance.periode().effetAu().orElse(null));
    }

    public Catalogue catalogue(CatalogueJpa ligne) {
        return new Catalogue(new CatalogueId(ligne.id()), new LocataireId(ligne.locataireId()), new CodeCatalogue(ligne.code()),
                new Libelles(libellesDe(ligne.libelles())));
    }

    public CatalogueVue vue(CatalogueJpa ligne) {
        return new CatalogueVue(ligne.id(), ligne.code(), libellesDe(ligne.libelles()));
    }

    public ValeurCatalogue valeur(ValeurCatalogueJpa ligne) {
        return new ValeurCatalogue(new ValeurCatalogue.Identite(new ValeurCatalogueId(ligne.id()), new LocataireId(ligne.locataireId()),
                new CatalogueId(ligne.catalogueId()), new CodeValeur(ligne.code())),
                new ValeurCatalogue.Presentation(new Libelles(libellesDe(ligne.libelles())), new OrdreAffichage(ligne.ordre())),
                periode(ligne.effetDu(), ligne.effetAu()), ligne.estSuspendue() ? Disponibilite.SUSPENDUE : Disponibilite.PROPOSEE);
    }

    public ValeurCatalogueVue vue(ValeurCatalogueJpa ligne, LocalDate jour) {
        boolean enVigueur = periode(ligne.effetDu(), ligne.effetAu()).estEnVigueurLe(jour) && !ligne.estSuspendue();
        return new ValeurCatalogueVue(ligne.id(), ligne.catalogueId(), ligne.code(), libellesDe(ligne.libelles()), ligne.ordre(),
                ligne.effetDu(), Optional.ofNullable(ligne.effetAu()), enVigueur, ligne.estSuspendue());
    }

    public static Correspondance correspondance(CorrespondanceJpa ligne) {
        return new Correspondance(new Correspondance.Identite(new CorrespondanceId(ligne.id()), new LocataireId(ligne.locataireId()),
                new CatalogueId(ligne.catalogueId())),
                new Correspondance.Origine(new SystemeSource(ligne.systemeSource()), new CodeSource(ligne.codeSource())),
                new ValeurCatalogueId(ligne.valeurCatalogueId()), periode(ligne.effetDu(), ligne.effetAu()));
    }

    public static CorrespondanceVue vue(CorrespondanceDepot.Ligne ligne, LocalDate jour) {
        CorrespondanceJpa correspondance = ligne.correspondance();
        return new CorrespondanceVue(correspondance.id(), correspondance.catalogueId(), correspondance.systemeSource(),
                correspondance.codeSource(), correspondance.valeurCatalogueId(), ligne.codeValeur(), correspondance.effetDu(),
                Optional.ofNullable(correspondance.effetAu()),
                periode(correspondance.effetDu(), correspondance.effetAu()).estEnVigueurLe(jour));
    }

    private Map<String, String> libellesDe(String document) {
        return json.readValue(document, LIBELLES);
    }

    private static PeriodeEffet periode(LocalDate effetDu, LocalDate effetAu) {
        return new PeriodeEffet(effetDu, Optional.ofNullable(effetAu));
    }
}
