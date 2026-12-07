package ca.vinaitsolution.pci.precaution.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.precaution.application.vue.PrecautionVue;
import ca.vinaitsolution.pci.precaution.domaine.entite.ParametresPrecaution;
import ca.vinaitsolution.pci.precaution.domaine.entite.Precaution;
import ca.vinaitsolution.pci.precaution.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.Declaration;
import ca.vinaitsolution.pci.precaution.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.Levee;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PrecautionId;
import ca.vinaitsolution.pci.precaution.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.precaution.infrastructure.persistance.jpa.ParametresPrecautionJpa;
import ca.vinaitsolution.pci.precaution.infrastructure.persistance.jpa.OrigineRepriseJpa;
import ca.vinaitsolution.pci.precaution.infrastructure.persistance.jpa.PrecautionJpa;

import java.util.Optional;

public final class PrecautionPersistanceMappeur {

    private PrecautionPersistanceMappeur() {
    }

    public static Precaution precaution(PrecautionJpa jpa) {
        return new Precaution(new PrecautionId(jpa.id()), new LocataireId(jpa.locataireId()), new Declaration(
                new PatientRef(jpa.patientId()), new InstallationRef(jpa.installationId()),
                new Declaration.Motivation(new ValeurRef(jpa.typeId()), new ValeurRef(jpa.motifId())), jpa.debut()),
                Optional.ofNullable(jpa.fin()).map(fin -> new Levee(fin, new ValeurRef(jpa.motifLeveeId()))));
    }

    public static PrecautionVue vue(PrecautionJpa jpa) {
        return new PrecautionVue(jpa.id(), jpa.patientId(), jpa.installationId(), jpa.typeId(), jpa.motifId(), jpa.debut(),
                Optional.ofNullable(jpa.fin()).map(fin -> new PrecautionVue.LeveeVue(fin, jpa.motifLeveeId())), Optional.empty());
    }

    /** Vue d'une précaution accompagnée de son origine de reprise, s'il en a une (ST-54). */
    public static PrecautionVue vue(PrecautionJpa jpa, Optional<OrigineRepriseJpa> origine) {
        PrecautionVue vue = vue(jpa);
        return new PrecautionVue(vue.id(), vue.patientId(), vue.installationId(), vue.typeId(), vue.motifId(), vue.debut(), vue.levee(),
                origine.map(OrigineRepriseJpa::origine).map(lue -> new PrecautionVue.Origine(lue.notes(), lue.prelevementLe(), lue.resultat())));
    }

    public static ParametresPrecaution parametres(ParametresPrecautionJpa jpa) {
        return new ParametresPrecaution(new LocataireId(jpa.locataireId()), new ParametresPrecaution.Designation(
                Optional.ofNullable(jpa.catalogueTypesId()).map(CatalogueRef::new),
                Optional.ofNullable(jpa.catalogueMotifsId()).map(CatalogueRef::new),
                Optional.ofNullable(jpa.catalogueMotifsLeveeId()).map(CatalogueRef::new)));
    }
}
