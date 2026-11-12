package ca.vinaitsolution.pci.exposition.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.port.ExpositionLecture;
import ca.vinaitsolution.pci.exposition.application.port.RepertoireDenominateurs;
import ca.vinaitsolution.pci.exposition.application.vue.PeriodeDenominateurVue;
import ca.vinaitsolution.pci.exposition.domaine.port.ParametresExpositionRepository;
import ca.vinaitsolution.pci.exposition.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ModeDenombrement;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Periode;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.parcours.application.port.PresenceSejours;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/** Dénominateurs publiés (ST-08) : patients-jours de parcours, cumuls du module selon le mode du tenant (règle 4 de ST-03 bis). */
@Repository
public class RepertoireDenominateursAdaptateur implements RepertoireDenominateurs {

    private final ExpositionLecture lecture;
    private final ParametresExpositionRepository parametres;
    private final PresenceSejours presence;

    public RepertoireDenominateursAdaptateur(ExpositionLecture lecture, ParametresExpositionRepository parametres,
                                             PresenceSejours presence) {
        this.lecture = lecture;
        this.parametres = parametres;
        this.presence = presence;
    }

    @Override
    public long patientsJours(LocataireId locataire, PeriodeDenominateurVue periode) {
        return presence.patientsJours(locataire, periode.installationId(), periode.debut(), periode.fin());
    }

    @Override
    public long exposition(LocataireId locataire, PeriodeDenominateurVue periode, String typeId) {
        UUID type = UUID.fromString(typeId);
        ModeDenombrement mode = parametres.charger(locataire).denombrements().modes()
                .getOrDefault(new ValeurRef(type), ModeDenombrement.JOURS);
        return lecture.cumuls(locataire, new InstallationRef(UUID.fromString(periode.installationId())),
                        new Periode(periode.debut(), periode.fin())).stream()
                .filter(cumul -> cumul.typeId().equals(type))
                .mapToLong(cumul -> mode == ModeDenombrement.JOURS ? cumul.jours() : cumul.debuts()).sum();
    }
}
