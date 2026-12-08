package ca.vinaitsolution.pci.precaution.doublure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.precaution.application.port.PrecautionLecture;
import ca.vinaitsolution.pci.precaution.application.port.StatutPrecautions;
import ca.vinaitsolution.pci.precaution.application.vue.PrecautionVue;
import ca.vinaitsolution.pci.precaution.domaine.entite.ParametresPrecaution;
import ca.vinaitsolution.pci.precaution.domaine.entite.Precaution;
import ca.vinaitsolution.pci.precaution.domaine.exception.PrecautionIntrouvable;
import ca.vinaitsolution.pci.precaution.domaine.port.ParametresPrecautionRepository;
import ca.vinaitsolution.pci.precaution.domaine.port.PrecautionRepository;
import ca.vinaitsolution.pci.precaution.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.Levee;
import ca.vinaitsolution.pci.precaution.domaine.valeur.OriginePrecaution;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PrecautionId;
import ca.vinaitsolution.pci.precaution.domaine.valeur.ValeurRef;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Doublure en mémoire des ports du module ; mêmes contrats que les adaptateurs JPA (PrecautionRepositoryContrat,
 * StatutPrecautionsContrat).
 */
public final class PrecautionMemoire implements PrecautionRepository, ParametresPrecautionRepository, PrecautionLecture,
        StatutPrecautions {

    private final Map<PrecautionId, Precaution> precautions = new HashMap<>();
    private final Map<PrecautionId, OriginePrecaution> origines = new HashMap<>();
    private final Map<LocataireId, ParametresPrecaution> parametres = new HashMap<>();

    @Override
    public void ajouter(Precaution precaution) {
        precautions.put(precaution.id(), copie(precaution));
    }

    @Override
    public void mettreAJour(Precaution precaution) {
        precautions.put(precaution.id(), copie(precaution));
    }

    @Override
    public void annoter(LocataireId locataire, PrecautionId id, OriginePrecaution origine) {
        charger(locataire, id).orElseThrow(PrecautionIntrouvable::new);
        origines.put(id, origine);
    }

    @Override
    public Optional<Precaution> charger(LocataireId locataire, PrecautionId id) {
        return Optional.ofNullable(precautions.get(id)).filter(precaution -> precaution.locataire().equals(locataire))
                .map(PrecautionMemoire::copie);
    }

    @Override
    public boolean existe(LocataireId locataire, PatientRef patient, ValeurRef type, LocalDateTime debut) {
        return precautions.values().stream().filter(precaution -> precaution.locataire().equals(locataire))
                .map(Precaution::declaration).anyMatch(declaration -> declaration.patient().equals(patient)
                        && declaration.motivation().type().equals(type) && declaration.debut().equals(debut));
    }

    @Override
    public ParametresPrecaution charger(LocataireId locataire) {
        return Optional.ofNullable(parametres.get(locataire))
                .map(courants -> new ParametresPrecaution(locataire, courants.designation()))
                .orElseGet(() -> ParametresPrecaution.initiaux(locataire));
    }

    @Override
    public void enregistrer(ParametresPrecaution courants) {
        parametres.put(courants.locataire(), new ParametresPrecaution(courants.locataire(), courants.designation()));
    }

    @Override
    public Page<PrecautionVue> precautions(LocataireId locataire, List<PatientRef> dossiers, Optional<Set<InstallationRef>> visibles,
                                           Pagination pagination) {
        List<PrecautionVue> toutes = precautions.values().stream()
                .filter(precaution -> precaution.locataire().equals(locataire)
                        && dossiers.contains(precaution.declaration().patient())
                        && visibles.map(installations -> installations.contains(precaution.declaration().installation()))
                        .orElse(true))
                .sorted(Comparator.comparing((Precaution precaution) -> precaution.declaration().debut()).reversed()
                        .thenComparing(precaution -> precaution.id().valeur()))
                .map(this::vue).toList();
        return new Page<>(toutes.stream().skip(pagination.decalage()).limit(pagination.taille()).toList(), pagination.page(),
                pagination.taille(), toutes.size());
    }

    private PrecautionVue vue(Precaution precaution) {
        return new PrecautionVue(precaution.id().valeur(), precaution.declaration().patient().valeur(),
                precaution.declaration().installation().valeur(), precaution.declaration().motivation().type().valeur(),
                precaution.declaration().motivation().motif().valeur(), precaution.declaration().debut(),
                precaution.levee().map(levee -> new PrecautionVue.LeveeVue(levee.fin(), levee.motif().valeur())),
                Optional.ofNullable(origines.get(precaution.id()))
                        .map(origine -> new PrecautionVue.Origine(origine.notes(), origine.prelevementLe(), origine.resultat())));
    }

    private static Precaution copie(Precaution precaution) {
        return new Precaution(precaution.id(), precaution.locataire(), precaution.declaration(), precaution.levee());
    }

    /** ST-51 : en vigueur pendant la journée — débutée avant sa fin, non levée ou levée depuis son début. */
    @Override
    public boolean estSousPrecautionsLe(LocataireId locataire, String patient, LocalDate jour) {
        PatientRef recherche = new PatientRef(UUID.fromString(patient));
        return precautions.values().stream().filter(precaution -> precaution.locataire().equals(locataire))
                .filter(precaution -> precaution.declaration().patient().equals(recherche))
                .filter(precaution -> precaution.declaration().debut().isBefore(jour.plusDays(1).atStartOfDay()))
                .anyMatch(precaution -> precaution.levee().map(Levee::fin).filter(fin -> fin.isBefore(jour.atStartOfDay())).isEmpty());
    }
}
