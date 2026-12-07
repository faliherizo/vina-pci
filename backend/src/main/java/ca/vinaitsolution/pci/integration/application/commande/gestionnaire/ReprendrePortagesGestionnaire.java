package ca.vinaitsolution.pci.integration.application.commande.gestionnaire;

import ca.vinaitsolution.pci.alerte.application.port.RepriseDePortages;
import ca.vinaitsolution.pci.alerte.application.vue.PortageReprisVue;
import ca.vinaitsolution.pci.integration.application.commande.ReprendrePortagesCommande;
import ca.vinaitsolution.pci.integration.application.mappeur.DescriptionRepriseMappeur;
import ca.vinaitsolution.pci.integration.application.vue.RepriseVue;
import ca.vinaitsolution.pci.integration.domaine.service.LecturePortagesRepris;
import ca.vinaitsolution.pci.integration.domaine.valeur.ChampPortageRepris;
import ca.vinaitsolution.pci.integration.domaine.valeur.DescriptionReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.IssueLigneReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.LignePortageRepris;
import ca.vinaitsolution.pci.integration.domaine.valeur.NatureReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.OrigineReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.PorteeReprise;

import java.util.List;

/**
 * Reprend les portages d'un fichier du système maison (ST-47, ADR 0050) : provenance, rapprochement et rapport par le cadre commun
 * {@link CadreRepriseGestionnaire} ; fichier lu selon le gabarit ou la description du pilote ; portage confié au module {@code alerte} par son port
 * publié (une transaction par portage).
 */
public class ReprendrePortagesGestionnaire {

    private final CadreRepriseGestionnaire cadre;
    private final RepriseDePortages portages;

    public ReprendrePortagesGestionnaire(CadreRepriseGestionnaire cadre, RepriseDePortages portages) {
        this.cadre = cadre;
        this.portages = portages;
    }

    public RepriseVue traiter(ReprendrePortagesCommande commande) {
        cadre.exigerProvenance(commande.locataire(), commande.saisie());
        DescriptionReprise<ChampPortageRepris> description = DescriptionRepriseMappeur.description(commande.saisie().description(),
                DescriptionReprise.GABARIT_PORTAGES);
        PorteeReprise portee = cadre.portee(commande.saisie());
        List<IssueLigneReprise> issues = LecturePortagesRepris.lire(commande.contenu(), description, portee).stream()
                .map(ligne -> switch (ligne) {
                    case LignePortageRepris.Lue lue -> reprendre(commande, lue);
                    case LignePortageRepris.HorsProfondeur hors -> IssueLigneReprise.de(hors.numero(), IssueLigneReprise.Sort.HORS_PROFONDEUR);
                    case LignePortageRepris.Refusee refusee -> IssueLigneReprise.rejetee(refusee.numero(), refusee.motif());
                }).toList();
        return cadre.conclure(commande.locataire(), new CadreRepriseGestionnaire.Nature(NatureReprise.PORTAGE, portee), commande.auteur(),
                issues);
    }

    private IssueLigneReprise reprendre(ReprendrePortagesCommande commande, LignePortageRepris.Lue lue) {
        return cadre.reprendre(commande.locataire(), commande.saisie().typeIdentifiant(),
                new CadreRepriseGestionnaire.LigneDuPatient(lue.numero(), lue.identifiant(), lue.complements().identite()),
                patient -> portages.reprendre(commande.locataire(), new PortageReprisVue(patient, new PortageReprisVue.Source(
                        commande.saisie().systemeSource().strip(), lue.agent()), lue.debut(),
                        lue.levee().map(levee -> new PortageReprisVue.Levee(levee.fin(), levee.motif())), commande.auteur(),
                        origine(lue.complements().origine()))).estDoublon());
    }

    private static PortageReprisVue.Origine origine(OrigineReprise origine) {
        return new PortageReprisVue.Origine(origine.notes(), origine.prelevement().map(OrigineReprise.Prelevement::le),
                origine.prelevement().map(OrigineReprise.Prelevement::resultat));
    }
}
