package ca.vinaitsolution.pci.analytique.application.requete.gestionnaire;

import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.AttributionUnitesGestionnaire;
import ca.vinaitsolution.pci.analytique.application.port.StrategieVentilation;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerIndicateurVentileRequete;
import ca.vinaitsolution.pci.analytique.application.vue.LigneVentileeVue;
import ca.vinaitsolution.pci.analytique.application.vue.ResultatIndicateurVue;
import ca.vinaitsolution.pci.analytique.application.vue.ResultatVentileVue;
import ca.vinaitsolution.pci.analytique.domaine.service.VentilationTaux;
import ca.vinaitsolution.pci.analytique.domaine.valeur.AxeVentilation;
import ca.vinaitsolution.pci.analytique.domaine.valeur.LigneVentilee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.port.Clienteles;
import ca.vinaitsolution.pci.organisation.application.port.InstallationLecture;
import ca.vinaitsolution.pci.organisation.application.vue.ClienteleVue;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Taux ventilé par clientèle (ST-36 b, C-68, Q-76) : les cas et les patients-jours de chaque unité (axe {@code UNITE}) sont cumulés
 * dans la clientèle de l'unité, valeur du catalogue désigné par le tenant (pédiatrie, néonatologie…). Les cas d'une unité sans
 * clientèle, ou dont la clientèle n'est plus une valeur du catalogue désigné, sont non attribués ; ses patients-jours restent au taux
 * global.
 */
public class VentilationParClienteleGestionnaire implements StrategieVentilation {

    private final TauxGlobalSejourGestionnaire taux;
    private final AttributionUnitesGestionnaire attribution;
    private final InstallationLecture installations;
    private final Clienteles clienteles;

    public VentilationParClienteleGestionnaire(TauxGlobalSejourGestionnaire taux, AttributionUnitesGestionnaire attribution,
                                               InstallationLecture installations, Clienteles clienteles) {
        this.taux = taux;
        this.attribution = attribution;
        this.installations = installations;
        this.clienteles = clienteles;
    }

    @Override
    public Optional<ResultatVentileVue> ventiler(CalculerIndicateurVentileRequete requete) {
        LocataireId locataire = requete.calcul().locataire();
        return taux.traiter(requete.calcul()).map(global -> {
            AttributionUnitesGestionnaire.Repartition repartition = attribution.repartir(locataire, global.indicateur().formule(),
                    TauxGlobalSejourGestionnaire.periode(global));
            Map<UUID, ClienteleVue> catalogue = clienteles.clienteles(locataire).stream()
                    .collect(Collectors.toMap(ClienteleVue::id, Function.identity()));
            Map<UUID, ClienteleVue> clienteleDe = new HashMap<>();
            TauxGlobalSejourGestionnaire.unites(installations, locataire, global).forEach(unite -> unite.clienteleId()
                    .map(catalogue::get).ifPresent(clientele -> clienteleDe.put(unite.id(), clientele)));
            return regrouper(global, repartition, clienteleDe);
        });
    }

    private static ResultatVentileVue regrouper(ResultatIndicateurVue global, AttributionUnitesGestionnaire.Repartition repartition,
                                                Map<UUID, ClienteleVue> clienteleDe) {
        Map<String, Long> numerateurs = new HashMap<>();
        Map<String, Long> denominateurs = new HashMap<>();
        long nonAttribues = repartition.nonAttribues();
        for (Map.Entry<UUID, Long> cas : repartition.numerateurs().entrySet()) {
            Optional<ClienteleVue> clientele = Optional.ofNullable(clienteleDe.get(cas.getKey()));
            clientele.ifPresent(trouvee -> numerateurs.merge(trouvee.id().toString(), cas.getValue(), Long::sum));
            nonAttribues += clientele.isPresent() ? 0 : cas.getValue();
        }
        repartition.denominateurs().forEach((unite, jours) -> Optional.ofNullable(clienteleDe.get(unite))
                .ifPresent(clientele -> denominateurs.merge(clientele.id().toString(), jours, Long::sum)));
        Map<String, ClienteleVue> parCle = clienteleDe.values().stream()
                .collect(Collectors.toMap(clientele -> clientele.id().toString(), Function.identity(), (premiere, seconde) -> premiere));
        return new ResultatVentileVue(global, AxeVentilation.CLIENTELE.name(), VentilationTaux.ventiler(numerateurs, denominateurs,
                global.indicateur().formule().multiplicateur()).stream().map(ligne -> ligne(parCle.get(ligne.cle()), ligne)).toList(),
                nonAttribues);
    }

    private static LigneVentileeVue ligne(ClienteleVue clientele, LigneVentilee ligne) {
        return new LigneVentileeVue(new LigneVentileeVue.Valeur(ligne.cle(), clientele.code(), Optional.empty(), clientele.libelles(),
                Optional.empty()), new ResultatIndicateurVue.Calcul(ligne.taux().numerateur(), ligne.taux().denominateur(),
                ligne.taux().valeur()));
    }
}
