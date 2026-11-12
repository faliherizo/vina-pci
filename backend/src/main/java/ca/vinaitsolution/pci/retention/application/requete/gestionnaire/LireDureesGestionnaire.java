package ca.vinaitsolution.pci.retention.application.requete.gestionnaire;

import ca.vinaitsolution.pci.retention.application.requete.LireDureesRequete;
import ca.vinaitsolution.pci.retention.application.vue.CategorieVue;
import ca.vinaitsolution.pci.retention.application.vue.DureesVue;
import ca.vinaitsolution.pci.retention.domaine.port.DureesRetentionRepository;
import ca.vinaitsolution.pci.retention.domaine.valeur.CategorieRetention;

import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Collectors;

/** Durées fixées et catégories proposées avec leurs bornes (MT-08 b, règle 1). */
public class LireDureesGestionnaire {

    private final DureesRetentionRepository politiques;

    public LireDureesGestionnaire(DureesRetentionRepository politiques) {
        this.politiques = politiques;
    }

    public Optional<DureesVue> traiter(LireDureesRequete requete) {
        return Optional.of(new DureesVue(politiques.charger(requete.locataire()).durees().entrySet().stream()
                .collect(Collectors.toMap(entree -> entree.getKey().name(), entree -> entree.getValue())),
                Arrays.stream(CategorieRetention.values()).map(c -> new CategorieVue(c.name(), c.minimum(), c.maximum())).toList()));
    }
}
