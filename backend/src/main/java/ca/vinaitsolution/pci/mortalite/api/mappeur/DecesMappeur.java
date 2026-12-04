package ca.vinaitsolution.pci.mortalite.api.mappeur;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.mortalite.api.dto.DecesReponse;
import ca.vinaitsolution.pci.mortalite.api.dto.RapportMortaliteReponse;
import ca.vinaitsolution.pci.mortalite.application.vue.DecesVue;
import ca.vinaitsolution.pci.mortalite.application.vue.LigneMortaliteVue;
import ca.vinaitsolution.pci.mortalite.application.vue.RapportMortaliteVue;

/** Vues du module mortalite vers les réponses de l'API. */
public final class DecesMappeur {

    private DecesMappeur() {
    }

    public static DecesReponse deces(DecesVue vue) {
        DecesVue.Origine origine = vue.origine();
        return new DecesReponse(vue.id(), vue.patientId(), vue.constat().installationId(), vue.constat().date(),
                vue.constat().cause().orElse(null), vue.constat().imputabilite(), vue.declaration().auteur(), vue.declaration().le(),
                new DecesReponse.OrigineReponse(origine.date(), origine.cause().orElse(null), origine.dateSaisieRemplacee().orElse(null),
                        origine.modification().map(DecesVue.Declaration::auteur).orElse(null),
                        origine.modification().map(DecesVue.Declaration::le).orElse(null)));
    }

    public static RapportMortaliteReponse rapport(RapportMortaliteVue vue) {
        return new RapportMortaliteReponse(new RapportMortaliteReponse.TotauxReponse(vue.totaux().deces(), vue.totaux().associes(),
                vue.totaux().attribuables()), new PageReponse<>(vue.lignes().elements().stream().map(DecesMappeur::ligne).toList(),
                vue.lignes().page(), vue.lignes().taille(), vue.lignes().total(), vue.lignes().totalPages()));
    }

    private static RapportMortaliteReponse.LigneReponse ligne(LigneMortaliteVue ligne) {
        return new RapportMortaliteReponse.LigneReponse(deces(ligne.deces()),
                ligne.portages().stream().map(portage -> new RapportMortaliteReponse.PortageReponse(portage.agentId(), portage.debut())).toList(),
                ligne.diagnostics().stream().map(cas -> new RapportMortaliteReponse.DiagnosticReponse(cas.casId(), cas.programmeId(), cas.debut(),
                        cas.estNosocomial())).toList(), ligne.estAssocie());
    }
}
