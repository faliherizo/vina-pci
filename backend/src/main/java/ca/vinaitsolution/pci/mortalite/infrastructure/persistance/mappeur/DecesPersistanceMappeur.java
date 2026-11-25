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
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Signature;
import ca.vinaitsolution.pci.mortalite.infrastructure.persistance.jpa.DecesJpa;

import java.util.Optional;

/** Passage entre l'entité JPA, l'agrégat {@link Deces} et la vue de lecture. */
public final class DecesPersistanceMappeur {

    private DecesPersistanceMappeur() {
    }

    public static Deces deces(DecesJpa jpa) {
        return new Deces(new Deces.Identite(new DecesId(jpa.getId()), new LocataireId(jpa.getLocataireId()), new PatientRef(jpa.getPatientId())),
                new Deces.Constat(new InstallationRef(jpa.getInstallationId()), jpa.getDateDeces(), new Cause(jpa.getCause()),
                        Imputabilite.valueOf(jpa.getImputabilite())),
                new Signature(new Acteur(jpa.getDeclarePar()), jpa.getDeclareLe()),
                Optional.ofNullable(jpa.getRetireLe()).map(le -> new Signature(new Acteur(jpa.getRetirePar()), le)));
    }

    public static DecesVue vue(DecesJpa jpa) {
        return new DecesVue(jpa.getId(), jpa.getPatientId(),
                new DecesVue.Constat(jpa.getInstallationId(), jpa.getDateDeces(), jpa.getCause(), jpa.getImputabilite()),
                new DecesVue.Declaration(jpa.getDeclarePar(), jpa.getDeclareLe()));
    }
}
