package ca.vinaitsolution.pci.exposition.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.commande.RecevoirActesCommande;
import ca.vinaitsolution.pci.exposition.application.vue.ActesRecusVue;
import ca.vinaitsolution.pci.exposition.domaine.entite.Exposition;
import ca.vinaitsolution.pci.exposition.domaine.port.ExpositionRepository;
import ca.vinaitsolution.pci.exposition.domaine.port.ParametresExpositionRepository;
import ca.vinaitsolution.pci.exposition.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ExpositionId;
import ca.vinaitsolution.pci.exposition.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PrecisionsIntervention;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Provenance;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Signature;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;

import java.util.Optional;
import java.util.UUID;

/**
 * Reçoit les actes d'un système source (ST-46, réponses C-52 et C-79, ADR 0051) : chaque code d'acte est traduit par la correspondance
 * en vigueur du tenant vers une valeur en vigueur de son catalogue des types d'exposition (MT-04) — aucun code figé. Le chirurgien est
 * traduit de même vers le catalogue des chirurgiens (ST-37). Le type de chirurgie (ST-21) n'est pas précisé : le code de l'acte est
 * celui de la source, pas un code de la nomenclature du tenant (ADR 0033), et une séance de dialyse n'en a pas. Est sans effet :
 * un tenant sans catalogue désigné, un acte futur, sans correspondance, ou déjà reçu (même patient, type et début). Signée
 * {@code hl7:<système source>}, de provenance « interface ».
 */
public class RecevoirActesGestionnaire {

    static final String AUTEUR_INTERFACE = "hl7:";

    private final ExpositionRepository expositions;
    private final ParametresExpositionRepository parametres;
    private final Correspondances correspondances;
    private final DeclarerExpositionGestionnaire.Services services;

    /** Ports publiés du référentiel : traduction des codes de la source ; catalogue des chirurgiens désigné. */
    public record Correspondances(ValeursCatalogue catalogues, ChirurgiensGestionnaire chirurgiens) {
    }

    /** Ce qui vaut pour tous les actes d'un message : catalogues désignés lus une seule fois. */
    private record Contexte(LocataireId locataire, CatalogueRef types, Optional<UUID> chirurgiens, ActesRecusVue recus,
                            Signature signature) {
    }

    public RecevoirActesGestionnaire(ExpositionRepository expositions, ParametresExpositionRepository parametres,
                                     Correspondances correspondances, DeclarerExpositionGestionnaire.Services services) {
        this.expositions = expositions;
        this.parametres = parametres;
        this.correspondances = correspondances;
        this.services = services;
    }

    /** Nombre d'expositions créées. */
    public int traiter(RecevoirActesCommande commande) {
        LocataireId locataire = commande.locataire();
        ActesRecusVue recus = commande.actes();
        Optional<CatalogueRef> types = parametres.charger(locataire).types();
        if (types.isEmpty()) {
            return 0;
        }
        Contexte contexte = new Contexte(locataire, types.get(), correspondances.chirurgiens().catalogue(locataire), recus,
                new Signature(new Acteur(AUTEUR_INTERFACE + recus.systemeSource()), services.horloge().maintenant()));
        return (int) recus.actes().stream().filter(acte -> recevoir(contexte, acte)).count();
    }

    private boolean recevoir(Contexte contexte, ActesRecusVue.Acte acte) {
        if (acte.moment().toLocalDate().isAfter(services.horloge().aujourdhui())) {
            return false;
        }
        Optional<ValeurRef> type = traduire(contexte, contexte.types().valeur().toString(), acte.code()).map(ValeurRef::new);
        PatientRef patient = new PatientRef(contexte.recus().patientId());
        if (type.isEmpty() || expositions.existe(contexte.locataire(), patient, type.get(), acte.moment())) {
            return false;
        }
        Exposition exposition = Exposition.declarer(new Exposition.Identite(new ExpositionId(services.generateur().nouveau()),
                        contexte.locataire()), new Exposition.Declaration(patient, type.get(),
                new InstallationRef(contexte.recus().installationId()), acte.moment(),
                new Exposition.Origine(Provenance.INTERFACE, contexte.signature())));
        exposition.preciser(new PrecisionsIntervention(chirurgien(contexte, acte), Optional.empty()));
        expositions.ajouter(exposition);
        return true;
    }

    /** Un chirurgien inconnu du tenant n'empêche pas l'exposition : il n'est simplement pas précisé (jamais deviné). */
    private Optional<PrecisionsIntervention.Chirurgien> chirurgien(Contexte contexte, ActesRecusVue.Acte acte) {
        return acte.chirurgien().flatMap(code -> contexte.chirurgiens()
                        .flatMap(catalogue -> traduireCode(contexte, catalogue.toString(), code)))
                .map(PrecisionsIntervention.Chirurgien::new);
    }

    private Optional<UUID> traduire(Contexte contexte, String catalogue, String code) {
        return valeur(contexte, catalogue, code).map(ValeurCatalogueVue::id);
    }

    private Optional<String> traduireCode(Contexte contexte, String catalogue, String code) {
        return valeur(contexte, catalogue, code).map(ValeurCatalogueVue::code);
    }

    /**
     * Valeur en vigueur aujourd'hui, comme pour une déclaration saisie : une valeur retirée depuis l'acte ne sert plus à déclarer
     * (ADR 0051, conséquences).
     */
    private Optional<ValeurCatalogueVue> valeur(Contexte contexte, String catalogue, String code) {
        return correspondances.catalogues().resoudre(contexte.locataire(), catalogue, contexte.recus().systemeSource(), code)
                .filter(ValeurCatalogueVue::estEnVigueur);
    }
}
