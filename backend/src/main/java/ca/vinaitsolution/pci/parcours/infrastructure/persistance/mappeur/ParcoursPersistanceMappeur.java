package ca.vinaitsolution.pci.parcours.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.vue.SejourVue;
import ca.vinaitsolution.pci.parcours.domaine.entite.Sejour;
import ca.vinaitsolution.pci.parcours.domaine.valeur.ContexteSejour;
import ca.vinaitsolution.pci.parcours.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.Mouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NatureMouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NumeroVisite;
import ca.vinaitsolution.pci.parcours.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.SejourId;
import ca.vinaitsolution.pci.parcours.domaine.valeur.UniteRef;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.jpa.SejourJpa;

import java.util.Optional;

/** Entités JPA ⇄ agrégat et vues du parcours. */
public final class ParcoursPersistanceMappeur {

    private ParcoursPersistanceMappeur() {
    }

    public static Sejour sejour(SejourJpa ligne) {
        return new Sejour(new SejourId(ligne.id()), new LocataireId(ligne.locataireId()),
                new ContexteSejour(new PatientRef(ligne.patientId()), new InstallationRef(ligne.installationId()),
                        new NumeroVisite(ligne.numeroVisite())),
                new Sejour.Historique(ligne.mouvements().stream().map(mouvement -> new Mouvement(
                        new UniteRef(mouvement.uniteId()), mouvement.debut(), NatureMouvement.valueOf(mouvement.nature())))
                        .toList(), Optional.ofNullable(ligne.sortiLe())));
    }

    public static SejourVue vue(SejourJpa ligne) {
        return new SejourVue(ligne.id(), ligne.installationId(), ligne.numeroVisite(), ligne.admisLe(),
                Optional.ofNullable(ligne.sortiLe()), ligne.mouvements().stream()
                .map(mouvement -> new SejourVue.MouvementVue(mouvement.uniteId(), mouvement.debut(), mouvement.nature()))
                .toList());
    }
}
