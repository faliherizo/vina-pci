package ca.vinaitsolution.pci.soutien.api.controller;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.soutien.api.dto.BilletReponse;
import ca.vinaitsolution.pci.soutien.api.dto.FileBilletsDemande;
import ca.vinaitsolution.pci.soutien.api.dto.ResumeBilletReponse;
import ca.vinaitsolution.pci.soutien.api.dto.SyntheseBilletsReponse;
import ca.vinaitsolution.pci.soutien.api.mappeur.SoutienMappeur;
import ca.vinaitsolution.pci.soutien.application.critere.CriteresBillets;
import ca.vinaitsolution.pci.soutien.application.requete.LireBilletPlateformeRequete;
import ca.vinaitsolution.pci.soutien.application.requete.LireSyntheseBilletsRequete;
import ca.vinaitsolution.pci.soutien.application.requete.ListerBilletsPlateformeRequete;
import ca.vinaitsolution.pci.soutien.application.requete.gestionnaire.LireBilletPlateformeGestionnaire;
import ca.vinaitsolution.pci.soutien.application.requete.gestionnaire.LireSyntheseBilletsGestionnaire;
import ca.vinaitsolution.pci.soutien.application.requete.gestionnaire.ListerBilletsPlateformeGestionnaire;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;
import java.util.UUID;

/** File des billets de tous les tenants pour le soutien de l'éditeur (ST-68, CA-4, ADR 0060). */
@RestController
@RequestMapping("/api/v1/plateforme/billets")
public class BilletsPlateformeController {

    private final ListerBilletsPlateformeGestionnaire liste;
    private final LireSyntheseBilletsGestionnaire synthese;
    private final LireBilletPlateformeGestionnaire lire;

    public BilletsPlateformeController(ListerBilletsPlateformeGestionnaire liste, LireSyntheseBilletsGestionnaire synthese,
                                       LireBilletPlateformeGestionnaire lire) {
        this.liste = liste;
        this.synthese = synthese;
        this.lire = lire;
    }

    @GetMapping
    public PageReponse<ResumeBilletReponse> lister(@ModelAttribute FileBilletsDemande filtres,
                                                   @RequestParam(defaultValue = "1") int page,
                                                   @RequestParam(defaultValue = "" + Pagination.TAILLE_PAR_DEFAUT) int taille) {
        return SoutienMappeur.billets(liste.traiter(new ListerBilletsPlateformeRequete(CriteresBillets.depuis(
                Optional.ofNullable(filtres.priorite()), Optional.ofNullable(filtres.statut()), filtres.ouvertsSeulement()),
                new Pagination(page, taille))));
    }

    @GetMapping("/synthese")
    public SyntheseBilletsReponse synthese() {
        return SoutienMappeur.synthese(synthese.traiter(new LireSyntheseBilletsRequete()));
    }

    @GetMapping("/{id}")
    public BilletReponse lire(@PathVariable UUID id) {
        return SoutienMappeur.billet(lire.traiter(new LireBilletPlateformeRequete(new BilletId(id))));
    }
}
