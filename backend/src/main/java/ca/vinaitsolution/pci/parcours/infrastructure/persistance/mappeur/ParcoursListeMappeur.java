package ca.vinaitsolution.pci.parcours.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.parcours.application.vue.CliniqueVue;
import ca.vinaitsolution.pci.parcours.application.vue.SejourListeVue;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.enregistrement.SejourListeEnregistrement;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.jpa.ContexteCliniqueJpa;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.jpa.SejourJpa;

import java.util.Map;
import java.util.Optional;

/** Ligne de la liste des séjours d'une installation → vue (ST-16 a, ST-20) : codes tels que reçus, traduits plus haut. */
public final class ParcoursListeMappeur {

    private ParcoursListeMappeur() {
    }

    public static SejourListeVue sejour(SejourListeEnregistrement ligne) {
        SejourJpa sejour = ligne.sejour();
        ContexteCliniqueJpa clinique = Optional.ofNullable(sejour.clinique()).orElse(ContexteCliniqueJpa.VIDE);
        String medecinNom = clinique.medecinNom();
        return new SejourListeVue(sejour.id(), sejour.patientId(), sejour.numeroVisite(), sejour.admisLe(), Optional.ofNullable(sejour.sortiLe()),
                ligne.dureeJours(), new CliniqueVue(Optional.ofNullable(clinique.medecinCode())
                .map(code -> new CliniqueVue.MedecinVue(code, medecinNom == null ? "" : medecinNom)),
                code(clinique.specialiteSysteme(), clinique.specialiteCode()), code(clinique.raisonSysteme(), clinique.raisonCode()),
                Optional.empty()),
                new SejourListeVue.ProfilVue(Optional.ofNullable(sejour.sexeCode()), Optional.ofNullable(sejour.ageAdmission())));
    }

    private static Optional<CliniqueVue.CodeVue> code(String systeme, String code) {
        return Optional.ofNullable(code).map(valeur -> new CliniqueVue.CodeVue(systeme == null ? "" : systeme, valeur, Map.of()));
    }
}
