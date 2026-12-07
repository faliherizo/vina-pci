package ca.vinaitsolution.pci.parcours.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.vue.RendezVousAttenduVue;
import ca.vinaitsolution.pci.parcours.domaine.entite.RendezVous;
import ca.vinaitsolution.pci.parcours.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.Planification;
import ca.vinaitsolution.pci.parcours.domaine.valeur.ReferenceRendezVous;
import ca.vinaitsolution.pci.parcours.domaine.valeur.RendezVousId;
import ca.vinaitsolution.pci.parcours.domaine.valeur.StatutRendezVous;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.jpa.RendezVousJpa;

import java.util.Optional;

/** Conversions de {@code parcours.rendez_vous} vers l'agrégat et la vue des porteurs attendus (ST-51). */
public final class RendezVousPersistanceMappeur {

    private RendezVousPersistanceMappeur() {
    }

    public static RendezVous rendezVous(RendezVousJpa ligne) {
        return new RendezVous(new RendezVousId(ligne.id()), new LocataireId(ligne.locataireId()),
                new RendezVous.Origine(new PatientRef(ligne.patientId()),
                        new ReferenceRendezVous(ligne.systemeSource(), ligne.identifiantSource())),
                new RendezVous.Etat(new Planification(ligne.debut(), new InstallationRef(ligne.installationId()),
                        Optional.ofNullable(ligne.clinique())), StatutRendezVous.valueOf(ligne.statut()), ligne.version(),
                        Optional.ofNullable(ligne.versionSignalee())));
    }

    public static RendezVousAttenduVue attendu(RendezVousJpa ligne) {
        return new RendezVousAttenduVue(ligne.id(), ligne.patientId(), ligne.installationId(), ligne.debut(),
                Optional.ofNullable(ligne.clinique()));
    }
}
