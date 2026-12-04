package ca.vinaitsolution.pci.patient.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.vue.FusionVue;
import ca.vinaitsolution.pci.patient.domaine.entite.FusionPatients;
import ca.vinaitsolution.pci.patient.domaine.valeur.FusionId;
import ca.vinaitsolution.pci.patient.domaine.valeur.MotifDefusion;
import ca.vinaitsolution.pci.patient.domaine.valeur.OrigineFusion;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.jpa.FusionPatientsJpa;

import java.util.Optional;

/** Fusion du domaine ↔ entité JPA ↔ vue. */
public final class FusionPatientsMappeur {

    private FusionPatientsMappeur() {
    }

    public static FusionPatientsJpa versJpa(FusionPatients fusion) {
        FusionPatients.Application application = fusion.historique().application();
        FusionPatientsJpa ligne = new FusionPatientsJpa(new FusionPatientsJpa.Cle(fusion.locataire().valeur(), fusion.id().valeur()),
                new FusionPatientsJpa.Parties(fusion.parties().survivant().valeur(), fusion.parties().absorbe().valeur()),
                new FusionPatientsJpa.Application(application.origine().texte(), application.le()));
        fusion.historique().defusion().ifPresent(defusion -> ligne.defaire(defusionJpa(defusion)));
        return ligne;
    }

    public static FusionPatientsJpa.Defusion defusionJpa(FusionPatients.Defusion defusion) {
        return new FusionPatientsJpa.Defusion(defusion.par().sujet(), defusion.le(), defusion.motif().texte());
    }

    public static FusionPatients versDomaine(FusionPatientsJpa ligne) {
        FusionPatientsJpa.Application application = ligne.application();
        return new FusionPatients(new LocataireId(ligne.cle().locataireId()), new FusionId(ligne.cle().id()),
                new FusionPatients.Parties(new PatientId(ligne.parties().survivant()), new PatientId(ligne.parties().absorbe())),
                new FusionPatients.Historique(new FusionPatients.Application(new OrigineFusion(application.origine()), application.le()),
                        Optional.ofNullable(ligne.defusion()).map(defusion -> new FusionPatients.Defusion(new Acteur(defusion.par()),
                                defusion.le(), new MotifDefusion(defusion.motif())))));
    }

    public static FusionVue vue(FusionPatientsJpa ligne) {
        return new FusionVue(ligne.cle().id(), ligne.parties().survivant(), ligne.parties().absorbe(), ligne.application().origine(),
                ligne.application().le(), Optional.ofNullable(ligne.defusion())
                .map(defusion -> new FusionVue.DefusionVue(defusion.par(), defusion.le(), defusion.motif())));
    }
}
