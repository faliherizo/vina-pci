package ca.vinaitsolution.pci.integration.application.commande.gestionnaire;

import ca.vinaitsolution.pci.integration.application.commande.ReprendreFichierCasCommande;
import ca.vinaitsolution.pci.integration.application.mappeur.DescriptionRepriseMappeur;
import ca.vinaitsolution.pci.integration.application.vue.RepriseVue;
import ca.vinaitsolution.pci.integration.domaine.service.LectureCasRepris;
import ca.vinaitsolution.pci.integration.domaine.valeur.ChampCasRepris;
import ca.vinaitsolution.pci.integration.domaine.valeur.DescriptionReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.IssueLigneReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.LigneCasRepris;
import ca.vinaitsolution.pci.integration.domaine.valeur.NatureReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.PorteeReprise;
import ca.vinaitsolution.pci.surveillance.application.port.RepriseDeCas;
import ca.vinaitsolution.pci.surveillance.application.vue.CasReprisVue;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Reprend les cas de surveillance d'un fichier du système maison (ST-49, ADR 0050) : provenance, rapprochement et rapport par le
 * cadre commun {@link CadreRepriseGestionnaire} ; fichier lu selon le gabarit des cas ou la description du pilote ; cas confié au
 * module {@code surveillance} par son port publié (une transaction par cas, aucune décision ni événement, ADR 0053).
 */
public class ReprendreFichierCasGestionnaire {

    private final CadreRepriseGestionnaire cadre;
    private final RepriseDeCas cas;

    public ReprendreFichierCasGestionnaire(CadreRepriseGestionnaire cadre, RepriseDeCas cas) {
        this.cadre = cadre;
        this.cas = cas;
    }

    public RepriseVue traiter(ReprendreFichierCasCommande commande) {
        cadre.exigerProvenance(commande.locataire(), commande.saisie());
        DescriptionReprise<ChampCasRepris> description = DescriptionRepriseMappeur.description(commande.saisie().description(),
                DescriptionReprise.GABARIT_CAS);
        PorteeReprise portee = cadre.portee(commande.saisie());
        List<IssueLigneReprise> issues = LectureCasRepris.lire(commande.contenu(), description, portee).stream()
                .map(ligne -> switch (ligne) {
                    case LigneCasRepris.Lu lu -> reprendre(commande, lu);
                    case LigneCasRepris.HorsProfondeur hors -> IssueLigneReprise.de(hors.numero(), IssueLigneReprise.Sort.HORS_PROFONDEUR);
                    case LigneCasRepris.Refusee refusee -> IssueLigneReprise.rejetee(refusee.numero(), refusee.motif());
                }).toList();
        return cadre.conclure(commande.locataire(), new CadreRepriseGestionnaire.Nature(NatureReprise.CAS, portee), commande.auteur(),
                issues);
    }

    private IssueLigneReprise reprendre(ReprendreFichierCasCommande commande, LigneCasRepris.Lu lu) {
        return cadre.reprendre(commande.locataire(), commande.saisie().typeIdentifiant(),
                new CadreRepriseGestionnaire.LigneDuPatient(lu.numero(), lu.identifiant(), Optional.empty()),
                patient -> cas.reprendre(commande.locataire(), vue(commande, lu, patient)).estDoublon());
    }

    private static CasReprisVue vue(ReprendreFichierCasCommande commande, LigneCasRepris.Lu lu, UUID patient) {
        LigneCasRepris.Codes codes = lu.codes();
        return new CasReprisVue(patient, new CasReprisVue.Source(commande.saisie().systemeSource().strip(), codes.installation(),
                codes.programme(), codes.etat()), lu.debut(), commande.auteur().sujet());
    }
}
