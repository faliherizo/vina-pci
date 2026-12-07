package ca.vinaitsolution.pci.integration.application.commande.gestionnaire;

import ca.vinaitsolution.pci.integration.application.commande.ReprendrePrecautionsCommande;
import ca.vinaitsolution.pci.integration.application.mappeur.DescriptionRepriseMappeur;
import ca.vinaitsolution.pci.integration.application.vue.RepriseVue;
import ca.vinaitsolution.pci.integration.domaine.service.LecturePrecautionsReprises;
import ca.vinaitsolution.pci.integration.domaine.valeur.ChampPrecautionReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.DescriptionReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.IssueLigneReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.LignePrecautionReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.NatureReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.OrigineReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.PorteeReprise;
import ca.vinaitsolution.pci.precaution.application.port.RepriseDePrecautions;
import ca.vinaitsolution.pci.precaution.application.vue.PrecautionReprisVue;

import java.util.List;
import java.util.UUID;

/**
 * Reprend les précautions additionnelles d'un fichier du système maison (ST-48, ADR 0050) : provenance, rapprochement et rapport par
 * le cadre commun {@link CadreRepriseGestionnaire} ; fichier lu selon le gabarit des précautions ou la description du pilote ; précaution confiée
 * au module {@code precaution} par son port publié (une transaction par précaution).
 */
public class ReprendrePrecautionsGestionnaire {

    private final CadreRepriseGestionnaire cadre;
    private final RepriseDePrecautions precautions;

    public ReprendrePrecautionsGestionnaire(CadreRepriseGestionnaire cadre, RepriseDePrecautions precautions) {
        this.cadre = cadre;
        this.precautions = precautions;
    }

    public RepriseVue traiter(ReprendrePrecautionsCommande commande) {
        cadre.exigerProvenance(commande.locataire(), commande.saisie());
        DescriptionReprise<ChampPrecautionReprise> description = DescriptionRepriseMappeur.description(commande.saisie().description(),
                DescriptionReprise.GABARIT_PRECAUTIONS);
        PorteeReprise portee = cadre.portee(commande.saisie());
        List<IssueLigneReprise> issues = LecturePrecautionsReprises.lire(commande.contenu(), description, portee).stream()
                .map(ligne -> switch (ligne) {
                    case LignePrecautionReprise.Lue lue -> reprendre(commande, lue);
                    case LignePrecautionReprise.HorsProfondeur hors ->
                            IssueLigneReprise.de(hors.numero(), IssueLigneReprise.Sort.HORS_PROFONDEUR);
                    case LignePrecautionReprise.Refusee refusee -> IssueLigneReprise.rejetee(refusee.numero(), refusee.motif());
                }).toList();
        return cadre.conclure(commande.locataire(), new CadreRepriseGestionnaire.Nature(NatureReprise.PRECAUTION, portee), commande.auteur(),
                issues);
    }

    private IssueLigneReprise reprendre(ReprendrePrecautionsCommande commande, LignePrecautionReprise.Lue lue) {
        return cadre.reprendre(commande.locataire(), commande.saisie().typeIdentifiant(),
                new CadreRepriseGestionnaire.LigneDuPatient(lue.numero(), lue.identifiant(), lue.complements().identite()),
                patient -> precautions.reprendre(commande.locataire(), vue(commande, lue, patient)).estDoublon());
    }

    private static PrecautionReprisVue vue(ReprendrePrecautionsCommande commande, LignePrecautionReprise.Lue lue, UUID patient) {
        LignePrecautionReprise.Codes codes = lue.codes();
        return new PrecautionReprisVue(patient, new PrecautionReprisVue.Source(commande.saisie().systemeSource().strip(),
                codes.installation(), codes.type(), codes.motif()), lue.debut(),
                lue.levee().map(levee -> new PrecautionReprisVue.Levee(levee.fin(), levee.motif())), origine(lue.complements().origine()));
    }

    private static PrecautionReprisVue.Origine origine(OrigineReprise origine) {
        return new PrecautionReprisVue.Origine(origine.notes(), origine.prelevement().map(OrigineReprise.Prelevement::le),
                origine.prelevement().map(OrigineReprise.Prelevement::resultat));
    }
}
