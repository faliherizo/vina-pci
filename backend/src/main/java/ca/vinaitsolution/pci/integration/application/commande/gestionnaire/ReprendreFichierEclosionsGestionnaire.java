package ca.vinaitsolution.pci.integration.application.commande.gestionnaire;

import ca.vinaitsolution.pci.eclosion.application.port.RepriseDEclosions;
import ca.vinaitsolution.pci.eclosion.application.vue.EclosionReprisVue;
import ca.vinaitsolution.pci.integration.application.commande.ReprendreFichierEclosionsCommande;
import ca.vinaitsolution.pci.integration.application.mappeur.DescriptionRepriseMappeur;
import ca.vinaitsolution.pci.integration.application.vue.RepriseVue;
import ca.vinaitsolution.pci.integration.domaine.service.LectureEclosionsReprises;
import ca.vinaitsolution.pci.integration.domaine.valeur.ChampEclosionReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.DescriptionReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.IssueLigneReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.LigneEclosionReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.NatureReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.PorteeReprise;

import java.util.List;

/**
 * Reprend les éclosions d'un fichier du système maison (ST-50, ADR 0050) : système source et rapport par le cadre commun
 * {@link CadreRepriseGestionnaire}, sans rapprochement de patient (une éclosion n'en désigne aucun) ; fichier lu selon le gabarit des
 * éclosions ou la description du pilote ; éclosion confiée au module {@code eclosion} par son port publié (une transaction par
 * éclosion, aucun événement ni rattachement de cas).
 */
public class ReprendreFichierEclosionsGestionnaire {

    private final CadreRepriseGestionnaire cadre;
    private final RepriseDEclosions eclosions;

    public ReprendreFichierEclosionsGestionnaire(CadreRepriseGestionnaire cadre, RepriseDEclosions eclosions) {
        this.cadre = cadre;
        this.eclosions = eclosions;
    }

    public RepriseVue traiter(ReprendreFichierEclosionsCommande commande) {
        cadre.exigerSystemeSource(commande.saisie());
        DescriptionReprise<ChampEclosionReprise> description = DescriptionRepriseMappeur.description(commande.saisie().description(),
                DescriptionReprise.GABARIT_ECLOSIONS);
        PorteeReprise portee = cadre.portee(commande.saisie());
        List<IssueLigneReprise> issues = LectureEclosionsReprises.lire(commande.contenu(), description, portee).stream()
                .map(ligne -> switch (ligne) {
                    case LigneEclosionReprise.Lue lue -> cadre.confier(lue.numero(),
                            () -> eclosions.reprendre(commande.locataire(), vue(commande, lue)).estDoublon());
                    case LigneEclosionReprise.HorsProfondeur hors -> IssueLigneReprise.de(hors.numero(),
                            IssueLigneReprise.Sort.HORS_PROFONDEUR);
                    case LigneEclosionReprise.Refusee refusee -> IssueLigneReprise.rejetee(refusee.numero(), refusee.motif());
                }).toList();
        return cadre.conclure(commande.locataire(), new CadreRepriseGestionnaire.Nature(NatureReprise.ECLOSION, portee), commande.auteur(),
                issues);
    }

    private static EclosionReprisVue vue(ReprendreFichierEclosionsCommande commande, LigneEclosionReprise.Lue lue) {
        LigneEclosionReprise.Codes codes = lue.codes();
        return new EclosionReprisVue(lue.numeroEclosion(), new EclosionReprisVue.Source(commande.saisie().systemeSource().strip(),
                codes.installations(), codes.categorie(), codes.agent(), codes.mesures()),
                new EclosionReprisVue.Periode(lue.periode().debut(), lue.periode().cloture()), commande.auteur().sujet());
    }
}
