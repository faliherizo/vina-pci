package ca.vinaitsolution.pci.eclosion.api.mappeur;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.eclosion.api.dto.CasRattacheReponse;
import ca.vinaitsolution.pci.eclosion.api.dto.CatalogueEclosionReponse;
import ca.vinaitsolution.pci.eclosion.api.dto.EclosionDetailReponse;
import ca.vinaitsolution.pci.eclosion.api.dto.EclosionReponse;
import ca.vinaitsolution.pci.eclosion.api.dto.ParametresEclosionReponse;
import ca.vinaitsolution.pci.eclosion.api.dto.PointCourbeReponse;
import ca.vinaitsolution.pci.eclosion.api.dto.RegleSignalDemande;
import ca.vinaitsolution.pci.eclosion.api.dto.RegleSignalReponse;
import ca.vinaitsolution.pci.eclosion.api.dto.SignalReponse;
import ca.vinaitsolution.pci.eclosion.api.dto.ValeurEclosionReponse;
import ca.vinaitsolution.pci.eclosion.application.vue.EclosionDetailVue;
import ca.vinaitsolution.pci.eclosion.application.vue.EclosionVue;
import ca.vinaitsolution.pci.eclosion.application.vue.ParametresEclosionVue;
import ca.vinaitsolution.pci.eclosion.application.vue.RegleSignalVue;
import ca.vinaitsolution.pci.eclosion.application.vue.SaisiePerimetreVue;
import ca.vinaitsolution.pci.eclosion.application.vue.SignalVue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/** Vues du module eclosion ⇄ DTO de l'API (ST-06). */
public final class EclosionMappeur {

    private EclosionMappeur() {
    }

    /** Listes absentes : vides ; éléments nuls ignorés (aucune NullPointerException sur une saisie incomplète). */
    public static SaisiePerimetreVue perimetre(List<UUID> lieux, List<UUID> mesures) {
        return new SaisiePerimetreVue(ensemble(lieux), ensemble(mesures));
    }

    public static List<RegleSignalVue> regles(List<RegleSignalDemande> regles) {
        return Optional.ofNullable(regles).orElse(List.of()).stream().filter(Objects::nonNull)
                .map(regle -> new RegleSignalVue(Optional.ofNullable(regle.programmeId()), Optional.ofNullable(regle.seuil()),
                        Optional.ofNullable(regle.fenetreJours()))).toList();
    }

    public static PageReponse<EclosionReponse> eclosions(Page<EclosionVue> page) {
        return new PageReponse<>(page.elements().stream().map(EclosionMappeur::eclosion).toList(), page.page(), page.taille(),
                page.total(), page.totalPages());
    }

    public static EclosionDetailReponse detail(EclosionDetailVue vue) {
        EclosionDetailVue.Suivi suivi = vue.suivi();
        return new EclosionDetailReponse(eclosion(vue.resume()), vue.ouverture().auteur(), vue.ouverture().le(), vue.mesures(),
                suivi.cas().stream().map(EclosionMappeur::cas).toList(),
                suivi.cloture().map(EclosionDetailVue.Signature::auteur).orElse(null),
                suivi.cloture().map(EclosionDetailVue.Signature::le).orElse(null),
                suivi.courbe().stream().map(point -> new PointCourbeReponse(point.jour(), point.nombre())).toList(), suivi.version(),
                vue.reprisDe().orElse(null));
    }

    public static List<SignalReponse> signaux(List<SignalVue> signaux) {
        return signaux.stream().map(signal -> new SignalReponse(signal.programmeId(), signal.regle().seuil(),
                signal.regle().fenetreJours(), signal.installationId(), signal.cas())).toList();
    }

    public static ParametresEclosionReponse parametres(ParametresEclosionVue vue) {
        ParametresEclosionVue.Valeurs valeurs = vue.valeurs();
        return new ParametresEclosionReponse(vue.designes().categories().orElse(null), vue.designes().agents().orElse(null),
                vue.designes().mesures().orElse(null), vue.designes().programmes().orElse(null),
                vue.catalogues().stream().map(catalogue -> new CatalogueEclosionReponse(catalogue.id(), catalogue.code(),
                        catalogue.libelles())).toList(), valeurs(valeurs.categories()), valeurs(valeurs.agents()),
                valeurs(valeurs.mesures()), valeurs(valeurs.programmes()), vue.regles().stream()
                .map(regle -> new RegleSignalReponse(regle.programmeId(), regle.seuil(), regle.fenetreJours())).toList());
    }

    private static EclosionReponse eclosion(EclosionVue vue) {
        return new EclosionReponse(vue.id(), vue.numero(), vue.classement().categorieId(), vue.classement().agentId().orElse(null),
                vue.periode().debut(), vue.periode().fin().orElse(null), vue.lieux(), vue.nombreCas());
    }

    private static CasRattacheReponse cas(EclosionDetailVue.CasRattacheVue vue) {
        Optional<EclosionDetailVue.CasObserveVue> observe = vue.observe();
        return new CasRattacheReponse(vue.casId(), observe.map(EclosionDetailVue.CasObserveVue::patientId).orElse(null),
                observe.map(EclosionDetailVue.CasObserveVue::programmeId).orElse(null),
                observe.flatMap(EclosionDetailVue.CasObserveVue::installationId).orElse(null),
                observe.map(EclosionDetailVue.CasObserveVue::debut).orElse(null), vue.justification(),
                vue.rattachement().auteur(), vue.rattachement().le());
    }

    private static List<ValeurEclosionReponse> valeurs(List<ValeurCatalogueVue> valeurs) {
        return valeurs.stream().map(valeur -> new ValeurEclosionReponse(valeur.id(), valeur.code(), valeur.libelles(),
                valeur.estEnVigueur())).toList();
    }

    private static Set<UUID> ensemble(List<UUID> valeurs) {
        return Optional.ofNullable(valeurs).orElse(List.of()).stream().filter(Objects::nonNull).collect(Collectors.toSet());
    }
}
