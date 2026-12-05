package ca.vinaitsolution.pci.integration.doublure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.integration.application.mappeur.RepriseMappeur;
import ca.vinaitsolution.pci.integration.application.port.RepriseLecture;
import ca.vinaitsolution.pci.integration.application.vue.LigneRejeteeVue;
import ca.vinaitsolution.pci.integration.application.vue.RepriseVue;
import ca.vinaitsolution.pci.integration.domaine.entite.Reprise;
import ca.vinaitsolution.pci.integration.domaine.port.RepriseRepository;
import ca.vinaitsolution.pci.integration.domaine.valeur.RepriseId;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Doublure des rapports de reprise, paginée comme l'adaptateur (du plus récent au plus ancien, lignes par numéro). */
public class RepriseMemoire implements RepriseRepository, RepriseLecture {

    private final List<Reprise> reprises = new ArrayList<>();

    @Override
    public void ajouter(Reprise reprise) {
        reprises.add(reprise);
    }

    @Override
    public Page<RepriseVue> reprises(LocataireId locataire, Pagination pagination) {
        List<Reprise> duTenant = reprises.stream().filter(reprise -> reprise.locataire().equals(locataire))
                .sorted(Comparator.comparing((Reprise reprise) -> reprise.chargement().le()).reversed()).toList();
        return new Page<>(duTenant.stream().skip(pagination.decalage()).limit(pagination.taille()).map(RepriseMemoire::vue).toList(),
                pagination.page(), pagination.taille(), duTenant.size());
    }

    @Override
    public Optional<Page<LigneRejeteeVue>> rejets(LocataireId locataire, RepriseId reprise, Pagination pagination) {
        return reprises.stream().filter(trouvee -> trouvee.locataire().equals(locataire) && trouvee.id().equals(reprise))
                .findFirst().map(trouvee -> new Page<>(trouvee.bilan().rejets().stream().skip(pagination.decalage()).limit(pagination.taille())
                        .map(rejet -> new LigneRejeteeVue(rejet.ligne(), rejet.cause())).toList(), pagination.page(), pagination.taille(),
                        trouvee.bilan().rejets().size()));
    }

    public List<Reprise> toutes() {
        return List.copyOf(reprises);
    }

    private static RepriseVue vue(Reprise reprise) {
        return RepriseMappeur.vue(reprise.id().valeur(), reprise.nature(), reprise.chargement().le(), reprise.bilan().volumes());
    }
}
