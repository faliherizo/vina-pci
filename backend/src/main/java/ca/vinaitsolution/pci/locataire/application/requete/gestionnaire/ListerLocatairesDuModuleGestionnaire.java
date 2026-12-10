package ca.vinaitsolution.pci.locataire.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.locataire.application.port.EtatsLocatairesLecture;
import ca.vinaitsolution.pci.locataire.application.port.ModulesConnus;
import ca.vinaitsolution.pci.locataire.application.requete.ListerLocatairesDuModuleRequete;
import ca.vinaitsolution.pci.locataire.application.vue.LocataireModuleVue;
import ca.vinaitsolution.pci.locataire.domaine.exception.ModuleIntrouvable;
import ca.vinaitsolution.pci.locataire.domaine.politique.PolitiqueActivationModules;
import ca.vinaitsolution.pci.locataire.domaine.valeur.CodeModule;

/** Tenants vus depuis un module (ST-65, CA-3), triés par code et paginés ; un module inconnu est introuvable. */
public class ListerLocatairesDuModuleGestionnaire {

    private final EtatsLocatairesLecture etats;
    private final ModulesConnus connus;

    public ListerLocatairesDuModuleGestionnaire(EtatsLocatairesLecture etats, ModulesConnus connus) {
        this.etats = etats;
        this.connus = connus;
    }

    public Page<LocataireModuleVue> traiter(ListerLocatairesDuModuleRequete requete) {
        PolitiqueActivationModules politique = connus.politique();
        CodeModule module = politique.connus().stream().filter(connu -> connu.valeur().equals(requete.module())).findFirst()
                .orElseThrow(ModuleIntrouvable::new);
        boolean estSocle = politique.estSocle(module);
        return etats.etats(requete.pagination()).convertir(etat -> new LocataireModuleVue(etat.id(), etat.code(), etat.nom(),
                etat.estActif(), estSocle || etat.aLeModule(module.valeur())));
    }
}
