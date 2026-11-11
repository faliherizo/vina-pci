package ca.vinaitsolution.pci.laboratoire.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.laboratoire.application.vue.ResultatVue;
import ca.vinaitsolution.pci.laboratoire.domaine.entite.ParametresLaboratoire;
import ca.vinaitsolution.pci.laboratoire.domaine.entite.Resultat;
import ca.vinaitsolution.pci.laboratoire.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.laboratoire.domaine.valeur.CodesObservation;
import ca.vinaitsolution.pci.laboratoire.domaine.valeur.OrigineResultat;
import ca.vinaitsolution.pci.laboratoire.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.laboratoire.domaine.valeur.ResultatId;
import ca.vinaitsolution.pci.laboratoire.domaine.valeur.SejourRef;
import ca.vinaitsolution.pci.laboratoire.domaine.valeur.StatutResultat;
import ca.vinaitsolution.pci.laboratoire.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.laboratoire.domaine.valeur.VersionResultat;
import ca.vinaitsolution.pci.laboratoire.infrastructure.persistance.jpa.ParametresLaboratoireJpa;
import ca.vinaitsolution.pci.laboratoire.infrastructure.persistance.jpa.ResultatJpa;
import ca.vinaitsolution.pci.laboratoire.infrastructure.persistance.jpa.VersionResultatJpa;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

public final class LaboratoirePersistanceMappeur {

    private LaboratoirePersistanceMappeur() {
    }

    public static Resultat resultat(ResultatJpa jpa) {
        return new Resultat(new ResultatId(jpa.id()), new LocataireId(jpa.locataireId()),
                new Resultat.Rattachement(new PatientRef(jpa.patientId()),
                        new OrigineResultat(jpa.systemeSource(), jpa.identifiantSource())),
                jpa.versions().stream().map(LaboratoirePersistanceMappeur::version).toList());
    }

    private static VersionResultat version(VersionResultatJpa jpa) {
        return new VersionResultat(StatutResultat.valueOf(jpa.statut()), Optional.ofNullable(jpa.sejourId()).map(SejourRef::new),
                new VersionResultat.Constats(new ValeurRef(jpa.typeSpecimenId()), jpa.preleveLe(),
                        Arrays.stream(jpa.organismes()).map(ValeurRef::new).toList()), jpa.recuLe());
    }

    public static ResultatVue resultatVue(ResultatJpa jpa) {
        List<VersionResultatJpa> versions = jpa.versions();
        return new ResultatVue(jpa.id(), jpa.patientId(), jpa.systemeSource(), jpa.identifiantSource(),
                IntStream.range(0, versions.size()).mapToObj(rang -> versionVue(rang + 1, versions.get(rang))).toList());
    }

    private static ResultatVue.VersionVue versionVue(int numero, VersionResultatJpa jpa) {
        return new ResultatVue.VersionVue(numero, jpa.statut(), Optional.ofNullable(jpa.sejourId()), jpa.typeSpecimenId(),
                List.of(jpa.organismes()), jpa.preleveLe(), jpa.recuLe());
    }

    public static ParametresLaboratoire parametres(ParametresLaboratoireJpa jpa) {
        return new ParametresLaboratoire(new LocataireId(jpa.locataireId()), new ParametresLaboratoire.Designation(
                Optional.ofNullable(jpa.catalogueSpecimensId()).map(CatalogueRef::new),
                Optional.ofNullable(jpa.catalogueOrganismesId()).map(CatalogueRef::new),
                new CodesObservation(List.of(jpa.codesObservation()))));
    }
}
