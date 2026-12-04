package ca.vinaitsolution.pci.mortalite.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.mortalite.application.commande.RecevoirDecesCommande;
import ca.vinaitsolution.pci.mortalite.application.vue.DecesSignaleVue;
import ca.vinaitsolution.pci.mortalite.domaine.entite.Deces;
import ca.vinaitsolution.pci.mortalite.domaine.port.DecesRepository;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Cause;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.DecesId;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Signature;
import ca.vinaitsolution.pci.referentiel.application.port.DesignationsCatalogues;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Reçoit un décès signalé par l'ADT (ST-34, R-3 à R-7, ADR 0044). C'est un décès si PID-30 = Y, si PID-29 est présent, ou si la
 * disposition de sortie (PV1-36) a une correspondance en vigueur vers le catalogue que le tenant désigne pour le rôle
 * {@code mortalite.disposition-deces} — aucune valeur figée. Date : PID-29, sinon celle de la sortie ; aucune, ou future : rien
 * n'est enregistré (jamais devinée). Sans décès actif, il est créé ; sinon l'agrégat applique la priorité entre ADT et saisie.
 */
public class RecevoirDecesGestionnaire {

    public static final String ROLE_DISPOSITION_DECES = "mortalite.disposition-deces";
    static final String AUTEUR_INTERFACE = "hl7:";

    private final DecesRepository deces;
    private final Correspondances correspondances;
    private final DeclarerDecesGestionnaire.Services services;

    /** Ports publiés du référentiel : catalogue désigné et traduction d'un code du système source. */
    public record Correspondances(DesignationsCatalogues designations, ValeursCatalogue catalogues) {
    }

    public RecevoirDecesGestionnaire(DecesRepository deces, Correspondances correspondances, DeclarerDecesGestionnaire.Services services) {
        this.deces = deces;
        this.correspondances = correspondances;
        this.services = services;
    }

    public boolean traiter(RecevoirDecesCommande commande) {
        LocataireId locataire = commande.locataire();
        DecesSignaleVue signale = commande.signale();
        DecesSignaleVue.Signalement signalement = signale.signalement();
        Optional<LocalDate> date = signalement.date().or(signalement::sortie)
                .filter(jour -> !jour.isAfter(services.horloge().aujourdhui()));
        if (date.isEmpty() || !estDeces(locataire, signale)) {
            return false;
        }
        Optional<Cause> cause = signalement.cause().map(Cause::new);
        Signature emetteur = new Signature(new Acteur(AUTEUR_INTERFACE + signale.systemeSource()), services.horloge().maintenant());
        PatientRef patient = new PatientRef(signale.patientId());
        Optional<Deces> actif = deces.actif(locataire, patient);
        if (actif.isPresent()) {
            boolean estModifie = actif.get().recevoirDeNouveau(date.get(), cause, emetteur);
            if (estModifie) {
                deces.mettreAJour(actif.get());
            }
            return estModifie;
        }
        deces.ajouter(Deces.recevoir(new Deces.Identite(new DecesId(services.generateur().nouveau()), locataire, patient),
                new Deces.Reception(new InstallationRef(signale.installationId()), date.get(), cause), emetteur));
        return true;
    }

    private boolean estDeces(LocataireId locataire, DecesSignaleVue signale) {
        DecesSignaleVue.Signalement signalement = signale.signalement();
        return signalement.estIndique() || signalement.date().isPresent() || signalement.disposition()
                .flatMap(code -> correspondances.designations().designe(locataire, ROLE_DISPOSITION_DECES)
                        .flatMap(catalogue -> correspondances.catalogues().resoudre(locataire, catalogue.toString(), signale.systemeSource(), code)))
                .isPresent();
    }
}
