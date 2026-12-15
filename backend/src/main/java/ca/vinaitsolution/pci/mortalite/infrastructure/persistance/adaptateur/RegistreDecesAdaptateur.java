package ca.vinaitsolution.pci.mortalite.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.mortalite.application.port.RegistreDeces;
import ca.vinaitsolution.pci.mortalite.application.vue.DecesVue;
import ca.vinaitsolution.pci.mortalite.application.vue.PeriodeDecesVue;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.mortalite.infrastructure.persistance.depot.DecesDepot;
import ca.vinaitsolution.pci.mortalite.infrastructure.persistance.jpa.DecesJpa;
import ca.vinaitsolution.pci.mortalite.infrastructure.persistance.mappeur.DecesPersistanceMappeur;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Lecture des décès actifs (ST-22) en projection {@link DecesVue}, sous RLS. */
@Repository
public class RegistreDecesAdaptateur implements RegistreDeces {

    /**
     * Ordre de PostgreSQL rétabli sur les deux moteurs : date du décès décroissante, puis identifiant dans sa forme textuelle (SQL
     * Server ordonne les {@code UNIQUEIDENTIFIER} autrement).
     */
    private static final Comparator<DecesVue> ORDRE = Comparator.comparing((DecesVue deces) -> deces.constat().date()).reversed()
            .thenComparing(deces -> deces.id().toString());

    private final DecesDepot depot;
    private final PorteeLocataire portee;

    public RegistreDecesAdaptateur(DecesDepot depot, PorteeLocataire portee) {
        this.depot = depot;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DecesVue> decesActif(LocataireId locataire, List<PatientRef> dossiers) {
        portee.appliquer(locataire);
        List<DecesJpa> actifs = depot.findByLocataireIdAndPatientIdInAndRetireLeIsNull(locataire.valeur(),
                dossiers.stream().map(PatientRef::valeur).toList());
        return dossiers.stream().flatMap(dossier -> actifs.stream().filter(deces -> deces.getPatientId().equals(dossier.valeur())))
                .findFirst().map(DecesPersistanceMappeur::vue);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DecesVue> periode(LocataireId locataire, PeriodeDecesVue periode, int borne) {
        if (periode.installations().filter(Set::isEmpty).isPresent()) {
            return List.of();
        }
        portee.appliquer(locataire);
        List<DecesJpa> deces = periode.installations().isPresent()
                ? depot.periodeDesInstallations(locataire.valeur(), periode, Limit.of(borne))
                : depot.periode(locataire.valeur(), periode, Limit.of(borne));
        return deces.stream().map(DecesPersistanceMappeur::vue).sorted(ORDRE).toList();
    }
}
