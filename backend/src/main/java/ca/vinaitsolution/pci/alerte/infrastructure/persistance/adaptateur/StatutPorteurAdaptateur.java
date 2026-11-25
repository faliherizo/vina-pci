package ca.vinaitsolution.pci.alerte.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.alerte.application.port.StatutPorteur;
import ca.vinaitsolution.pci.alerte.application.vue.PortageActifVue;
import ca.vinaitsolution.pci.alerte.domaine.entite.Portage;
import ca.vinaitsolution.pci.alerte.domaine.port.PortageRepository;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/** Statut de porteur publié au module mortalite (ST-22), lu par le dépôt des portages (qui applique la portée du tenant). */
@Repository
public class StatutPorteurAdaptateur implements StatutPorteur {

    private final PortageRepository portages;

    public StatutPorteurAdaptateur(PortageRepository portages) {
        this.portages = portages;
    }

    @Override
    public List<PortageActifVue> actifsLe(LocataireId locataire, String patient, LocalDate jour) {
        return portages.actifsLe(locataire, new PatientRef(UUID.fromString(patient)), jour).stream().map(StatutPorteurAdaptateur::vue)
                .sorted(Comparator.comparing(PortageActifVue::debut).thenComparing(vue -> vue.portageId().toString())).toList();
    }

    private static PortageActifVue vue(Portage portage) {
        return new PortageActifVue(portage.id().valeur(), portage.declaration().agent().valeur(), portage.declaration().debut());
    }
}
