package ca.vinaitsolution.pci.soutien.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.application.port.LocataireLecture;
import ca.vinaitsolution.pci.locataire.application.vue.LocataireVue;
import ca.vinaitsolution.pci.soutien.application.port.BilletsPlateformeLecture;
import ca.vinaitsolution.pci.soutien.application.requete.ListerBilletsPlateformeRequete;
import ca.vinaitsolution.pci.soutien.application.vue.ResumeBilletVue;

import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * File des billets de tous les tenants pour le soutien de l'éditeur (ST-68, CA-4), avec le code de chaque tenant lu au registre ;
 * un tenant effacé garde son identifiant.
 */
public class ListerBilletsPlateformeGestionnaire {

    private final BilletsPlateformeLecture lecture;
    private final LocataireLecture registre;
    private final Horloge horloge;

    public ListerBilletsPlateformeGestionnaire(BilletsPlateformeLecture lecture, LocataireLecture registre, Horloge horloge) {
        this.lecture = lecture;
        this.registre = registre;
        this.horloge = horloge;
    }

    public Page<ResumeBilletVue> traiter(ListerBilletsPlateformeRequete requete) {
        Page<ResumeBilletVue> page = lecture.lister(requete.criteres(), requete.pagination(), horloge.maintenant());
        // Une seule lecture du registre par tenant présent sur la page, et non une par billet (normes §6.4).
        Map<UUID, String> codes = page.elements().stream().map(ResumeBilletVue::locataireId).distinct()
                .collect(Collectors.toMap(Function.identity(), this::code));
        return page.convertir(resume -> resume.avecCode(codes.get(resume.locataireId())));
    }

    private String code(UUID locataire) {
        return registre.parIdentifiant(new LocataireId(locataire)).map(LocataireVue::code).orElse(locataire.toString());
    }
}
