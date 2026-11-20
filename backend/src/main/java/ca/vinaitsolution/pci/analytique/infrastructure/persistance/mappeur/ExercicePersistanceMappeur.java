package ca.vinaitsolution.pci.analytique.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.analytique.domaine.entite.ExerciceFinancier;
import ca.vinaitsolution.pci.analytique.domaine.valeur.BornesPeriode;
import ca.vinaitsolution.pci.analytique.domaine.valeur.ExerciceId;
import ca.vinaitsolution.pci.analytique.domaine.valeur.NomExercice;
import ca.vinaitsolution.pci.analytique.domaine.valeur.PeriodeFinanciere;
import ca.vinaitsolution.pci.analytique.infrastructure.persistance.jpa.ExerciceFinancierJpa;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.util.List;

/** Exercice financier ⇄ entité JPA (ST-16 b) : périodes en JSON, dans l'ordre de leur numéro. */
@Component
public class ExercicePersistanceMappeur {

    private static final TypeReference<List<PeriodeJson>> PERIODES = new TypeReference<>() {
    };

    private final JsonMapper json;

    public ExercicePersistanceMappeur(JsonMapper json) {
        this.json = json;
    }

    /** Forme stockée d'une période (bornes incluses, dates ISO). */
    record PeriodeJson(LocalDate debut, LocalDate fin) {
    }

    public ExerciceFinancierJpa versJpa(ExerciceFinancier exercice) {
        return new ExerciceFinancierJpa(exercice.id().valeur(), exercice.locataire().valeur(), exercice.nom().valeur(), periodes(exercice));
    }

    public String periodes(ExerciceFinancier exercice) {
        return json.writeValueAsString(exercice.periodes().stream().map(PeriodeFinanciere::bornes)
                .map(bornes -> new PeriodeJson(bornes.debut(), bornes.fin())).toList());
    }

    public ExerciceFinancier exercice(ExerciceFinancierJpa jpa) {
        return new ExerciceFinancier(new ExerciceId(jpa.id()), new LocataireId(jpa.locataireId()), new NomExercice(jpa.nom()),
                json.readValue(jpa.periodes(), PERIODES).stream().map(periode -> new BornesPeriode(periode.debut(), periode.fin()))
                        .toList());
    }
}
