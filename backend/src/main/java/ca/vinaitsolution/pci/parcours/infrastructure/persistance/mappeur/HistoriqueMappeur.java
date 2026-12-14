package ca.vinaitsolution.pci.parcours.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.parcours.domaine.valeur.Mouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NatureMouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.UniteRef;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.enregistrement.MouvementSejourEnregistrement;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/** Mouvements lus en projection (ST-36 b, ST-17) → historique de chaque séjour, dans l'ordre de leur rang. */
public final class HistoriqueMappeur {

    private HistoriqueMappeur() {
    }

    public static Map<UUID, List<Mouvement>> historiques(List<MouvementSejourEnregistrement> lus) {
        return lus.stream().sorted(Comparator.comparingInt(MouvementSejourEnregistrement::rang))
                .collect(Collectors.groupingBy(MouvementSejourEnregistrement::sejourId,
                        Collectors.mapping(HistoriqueMappeur::mouvement, Collectors.toList())));
    }

    private static Mouvement mouvement(MouvementSejourEnregistrement lu) {
        return new Mouvement(new UniteRef(lu.uniteId()), lu.debut(), NatureMouvement.valueOf(lu.nature()), Optional.ofNullable(lu.annuleLe()));
    }
}
