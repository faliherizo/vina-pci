package ca.vinaitsolution.pci.mortalite.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.mortalite.application.vue.DecesVue;
import ca.vinaitsolution.pci.mortalite.domaine.entite.Deces;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Cause;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.DecesId;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Imputabilite;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Provenance;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Signature;
import ca.vinaitsolution.pci.mortalite.infrastructure.persistance.jpa.DecesJpa;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

/** Passage entre l'entité JPA (ou une ligne lue), l'agrégat {@link Deces} et la vue de lecture. */
public final class DecesPersistanceMappeur {

    private DecesPersistanceMappeur() {
    }

    public static Deces deces(DecesJpa jpa) {
        return new Deces(new Deces.Identite(new DecesId(jpa.getId()), new LocataireId(jpa.getLocataireId()), new PatientRef(jpa.getPatientId())),
                new Deces.Constat(new InstallationRef(jpa.getInstallationId()), jpa.getDateDeces(), Optional.ofNullable(jpa.getCause()).map(Cause::new),
                        Imputabilite.valueOf(jpa.getImputabilite())),
                new Deces.Origine(Provenance.valueOf(jpa.getOrigineDate()), Optional.ofNullable(jpa.getOrigineCause()).map(Provenance::valueOf),
                        Optional.ofNullable(jpa.getDateSaisieRemplacee())),
                new Deces.Suivi(new Signature(new Acteur(jpa.getDeclarePar()), jpa.getDeclareLe()),
                        signature(jpa.getModifiePar(), jpa.getModifieLe()), signature(jpa.getRetirePar(), jpa.getRetireLe())));
    }

    public static DecesVue vue(DecesJpa jpa) {
        return new DecesVue(jpa.getId(), jpa.getPatientId(),
                new DecesVue.Constat(jpa.getInstallationId(), jpa.getDateDeces(), Optional.ofNullable(jpa.getCause()), jpa.getImputabilite()),
                new DecesVue.Declaration(jpa.getDeclarePar(), jpa.getDeclareLe()), origine(new Provenances(jpa.getOrigineDate(),
                        jpa.getOrigineCause(), jpa.getDateSaisieRemplacee()), jpa.getModifiePar(), jpa.getModifieLe()));
    }

    /** Colonnes de provenance telles que lues (la cause et la date remplacée peuvent être nulles). */
    public record Provenances(String date, String cause, LocalDate dateSaisieRemplacee) {
    }

    /** Provenance d'une vue, à partir des colonnes lues par JPA ou par une requête de lecture. */
    public static DecesVue.Origine origine(Provenances provenances, String modifiePar, Instant modifieLe) {
        return new DecesVue.Origine(provenances.date(), Optional.ofNullable(provenances.cause()),
                Optional.ofNullable(provenances.dateSaisieRemplacee()),
                Optional.ofNullable(modifieLe).map(le -> new DecesVue.Declaration(modifiePar, le)));
    }

    private static Optional<Signature> signature(String auteur, Instant le) {
        return Optional.ofNullable(le).map(moment -> new Signature(new Acteur(auteur), moment));
    }
}
