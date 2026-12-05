package ca.vinaitsolution.pci.mortalite.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.mortalite.application.port.RegistreDeces;
import ca.vinaitsolution.pci.mortalite.application.vue.DecesVue;
import ca.vinaitsolution.pci.mortalite.application.vue.PeriodeDecesVue;
import ca.vinaitsolution.pci.mortalite.domaine.entite.Deces;
import ca.vinaitsolution.pci.mortalite.domaine.port.DecesRepository;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Cause;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.DecesId;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Provenance;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Décès en mémoire : même contrat que les adaptateurs PostgreSQL (dépôt et registre). */
public final class DecesMemoire implements DecesRepository, RegistreDeces {

    private final List<Deces> tous = new ArrayList<>();

    @Override
    public void ajouter(Deces deces) {
        tous.add(deces);
    }

    @Override
    public Optional<Deces> charger(LocataireId locataire, DecesId deces) {
        return tous.stream().filter(un -> un.locataire().equals(locataire) && un.id().equals(deces)).findFirst();
    }

    @Override
    public Optional<Deces> actif(LocataireId locataire, PatientRef patient) {
        return tous.stream().filter(un -> un.locataire().equals(locataire) && un.patient().equals(patient) && un.estActif()).findFirst();
    }

    @Override
    public void mettreAJour(Deces deces) {
        // L'agrégat en mémoire est la référence elle-même : rien à recopier.
    }

    @Override
    public Optional<DecesVue> decesActif(LocataireId locataire, List<PatientRef> dossiers) {
        return dossiers.stream().flatMap(dossier -> actif(locataire, dossier).stream()).findFirst().map(DecesMemoire::vue);
    }

    @Override
    public List<DecesVue> periode(LocataireId locataire, PeriodeDecesVue periode, int borne) {
        return tous.stream().filter(un -> un.locataire().equals(locataire) && un.estActif()
                        && !un.constat().date().isBefore(periode.debut()) && !un.constat().date().isAfter(periode.fin())
                        && periode.installations().map(admises -> admises.contains(un.constat().installation().valeur())).orElse(true))
                .sorted(Comparator.comparing((Deces un) -> un.constat().date()).reversed().thenComparing(un -> un.id().valeur().toString()))
                .limit(borne).map(DecesMemoire::vue).toList();
    }

    private static DecesVue vue(Deces deces) {
        Deces.Origine origine = deces.origine();
        return new DecesVue(deces.id().valeur(), deces.patient().valeur(), new DecesVue.Constat(deces.constat().installation().valeur(),
                deces.constat().date(), deces.constat().cause().map(Cause::texte), deces.constat().imputabilite().name()),
                new DecesVue.Declaration(deces.declaration().auteur().sujet(), deces.declaration().le()),
                new DecesVue.Origine(origine.date().name(), origine.cause().map(Provenance::name), origine.dateSaisieRemplacee(),
                        deces.modification().map(signature -> new DecesVue.Declaration(signature.auteur().sujet(), signature.le()))));
    }
}
