package ca.vinaitsolution.pci.parcours.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.parcours.application.vue.ReadmissionVue;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.enregistrement.ReadmissionEnregistrement;

import java.time.temporal.ChronoUnit;
import java.util.Optional;

/** Réadmission lue (ST-18) → vue ; l'écart est compté en jours entiers entre les dates de sortie et de réadmission. */
public final class ReadmissionMappeur {

    private ReadmissionMappeur() {
    }

    public static ReadmissionVue readmission(ReadmissionEnregistrement ligne) {
        return new ReadmissionVue(ligne.sejourIndex(), ligne.visiteIndex(), ligne.sortiLe(), ligne.patientId(),
                Optional.of(ligne.sejourReadmission()), Optional.of(ligne.installationReadmission()), ligne.readmisLe(),
                ChronoUnit.DAYS.between(ligne.sortiLe().toLocalDate(), ligne.readmisLe().toLocalDate()));
    }
}
