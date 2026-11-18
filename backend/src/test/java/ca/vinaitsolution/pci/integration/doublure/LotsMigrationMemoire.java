package ca.vinaitsolution.pci.integration.doublure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.integration.application.mappeur.LotMigrationMappeur;
import ca.vinaitsolution.pci.integration.application.port.LotMigrationLecture;
import ca.vinaitsolution.pci.integration.application.vue.LotMigrationVue;
import ca.vinaitsolution.pci.integration.domaine.entite.LotMigration;
import ca.vinaitsolution.pci.integration.domaine.port.LotMigrationRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Doublure des rapports de lots de migration, paginée comme l'adaptateur (du plus récent au plus ancien). */
public class LotsMigrationMemoire implements LotMigrationRepository, LotMigrationLecture {

    private final List<LotMigration> lots = new ArrayList<>();

    @Override
    public void ajouter(LotMigration lot) {
        lots.add(lot);
    }

    @Override
    public Page<LotMigrationVue> lots(LocataireId locataire, Pagination pagination) {
        List<LotMigration> duTenant = lots.stream().filter(lot -> lot.locataire().equals(locataire))
                .sorted(Comparator.comparing((LotMigration lot) -> lot.chargement().le()).reversed()).toList();
        return new Page<>(duTenant.stream().skip(pagination.decalage()).limit(pagination.taille()).map(LotMigrationMappeur::vue).toList(),
                pagination.page(), pagination.taille(), duTenant.size());
    }
}
