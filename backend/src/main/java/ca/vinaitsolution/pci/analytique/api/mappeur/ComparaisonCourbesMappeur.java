package ca.vinaitsolution.pci.analytique.api.mappeur;

import ca.vinaitsolution.pci.analytique.api.dto.ComparaisonCourbesDemande;
import ca.vinaitsolution.pci.analytique.api.dto.ComparaisonCourbesReponse;
import ca.vinaitsolution.pci.analytique.api.dto.PointCourbeReponse;
import ca.vinaitsolution.pci.analytique.api.dto.SerieCourbeReponse;
import ca.vinaitsolution.pci.analytique.application.requete.ComparerCourbesRequete;
import ca.vinaitsolution.pci.analytique.application.vue.ComparaisonCourbesVue;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Comparaison de courbes (ST-35) : paramètres de requête → requête, vue → réponse ; installations nulles ignorées. */
public final class ComparaisonCourbesMappeur {

    private ComparaisonCourbesMappeur() {
    }

    public static ComparerCourbesRequete requete(LocataireId locataire, ComparaisonCourbesDemande demande) {
        List<UUID> installations = Objects.requireNonNullElse(demande.installationId(), List.<UUID>of()).stream()
                .filter(Objects::nonNull).toList();
        return new ComparerCourbesRequete(locataire, Optional.ofNullable(demande.programmeId()), Optional.ofNullable(demande.mode()),
                installations, Optional.ofNullable(demande.debut()), Optional.ofNullable(demande.fin()),
                Optional.ofNullable(demande.granularite()));
    }

    public static ComparaisonCourbesReponse reponse(ComparaisonCourbesVue vue) {
        return new ComparaisonCourbesReponse(vue.programmeId(), vue.mode(), vue.granularite(), vue.series().stream()
                .map(serie -> new SerieCourbeReponse(serie.installationId().orElse(null), serie.debut(), serie.fin(), serie.points().stream()
                        .map(point -> new PointCourbeReponse(point.debut(), point.cas())).toList())).toList());
    }
}
