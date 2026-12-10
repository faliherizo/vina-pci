package ca.vinaitsolution.pci.locataire.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.locataire.application.port.EtatsLocatairesLecture;
import ca.vinaitsolution.pci.locataire.application.port.ModulesConnus;
import ca.vinaitsolution.pci.locataire.application.requete.LireSynthesePlateformeRequete;
import ca.vinaitsolution.pci.locataire.application.vue.AdoptionModuleVue;
import ca.vinaitsolution.pci.locataire.application.vue.EtatLocataireVue;
import ca.vinaitsolution.pci.locataire.application.vue.SynthesePlateformeVue;
import ca.vinaitsolution.pci.locataire.domaine.politique.PolitiqueActivationModules;
import ca.vinaitsolution.pci.locataire.domaine.valeur.CodeModule;

import java.util.ArrayList;
import java.util.List;

/**
 * Vue d'ensemble de la console (ST-65, CA-1) : décompte des tenants par statut et, pour chaque module connu, le nombre de tenants où
 * il est actif. Un module du socle est actif partout (ADR 0019) ; un tenant suspendu compte, ses modules restant tels quels.
 */
public class LireSynthesePlateformeGestionnaire {

    private final EtatsLocatairesLecture etats;
    private final ModulesConnus connus;

    public LireSynthesePlateformeGestionnaire(EtatsLocatairesLecture etats, ModulesConnus connus) {
        this.etats = etats;
        this.connus = connus;
    }

    /** Un seul agrégat, dont la liste des modules est bornée par le catalogue déclaré par le code. */
    @ReferentielBorne
    public SynthesePlateformeVue traiter(LireSynthesePlateformeRequete requete) {
        List<EtatLocataireVue> locataires = tousLesEtats();
        PolitiqueActivationModules politique = connus.politique();
        long actifs = locataires.stream().filter(EtatLocataireVue::estActif).count();
        List<AdoptionModuleVue> modules = politique.connus().stream().sorted()
                .map(module -> adoption(politique, module, locataires)).toList();
        return new SynthesePlateformeVue(locataires.size(), actifs, locataires.size() - actifs, modules);
    }

    /** Parcourt le registre par lots, comme le calcul des préfactures. */
    private List<EtatLocataireVue> tousLesEtats() {
        List<EtatLocataireVue> tous = new ArrayList<>();
        Page<EtatLocataireVue> lot;
        int rang = 1;
        do {
            lot = etats.etats(new Pagination(rang++, Pagination.TAILLE_MAXIMALE));
            tous.addAll(lot.elements());
        } while (lot.page() < lot.totalPages());
        return tous;
    }

    private static AdoptionModuleVue adoption(PolitiqueActivationModules politique, CodeModule module,
                                              List<EtatLocataireVue> locataires) {
        boolean estSocle = politique.estSocle(module);
        long avecLeModule = estSocle ? locataires.size()
                : locataires.stream().filter(locataire -> locataire.aLeModule(module.valeur())).count();
        return new AdoptionModuleVue(module.valeur(), estSocle, codes(politique.dependancesDe(module).stream().sorted().toList()),
                codes(politique.connus().stream().filter(autre -> politique.dependancesDe(autre).contains(module)).sorted().toList()),
                avecLeModule);
    }

    private static List<String> codes(List<CodeModule> modules) {
        return modules.stream().map(CodeModule::valeur).toList();
    }
}
