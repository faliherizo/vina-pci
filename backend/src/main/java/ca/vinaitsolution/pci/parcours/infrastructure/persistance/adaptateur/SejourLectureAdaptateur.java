package ca.vinaitsolution.pci.parcours.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.parcours.application.critere.CriteresSejours;
import ca.vinaitsolution.pci.parcours.application.port.SejourLecture;
import ca.vinaitsolution.pci.parcours.application.vue.SejourListeVue;
import ca.vinaitsolution.pci.parcours.application.vue.SejourVue;
import ca.vinaitsolution.pci.parcours.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.depot.SejourDepot;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.depot.SejoursInstallationDepot;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.mappeur.ParcoursListeMappeur;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.mappeur.ParcoursPersistanceMappeur;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public class SejourLectureAdaptateur implements SejourLecture {

    private final SejourDepot depot;
    private final PorteeLocataire portee;
    private final SejoursInstallationDepot liste;

    public SejourLectureAdaptateur(SejourDepot depot, PorteeLocataire portee, SejoursInstallationDepot liste) {
        this.depot = depot;
        this.portee = portee;
        this.liste = liste;
    }

    @Override
    @ReferentielBorne
    @Transactional(readOnly = true)
    public List<SejourVue> sejoursDe(LocataireId locataire, List<PatientRef> dossiers) {
        portee.appliquer(locataire);
        return depot.findFirst200ByLocataireIdAndPatientIdInOrderByAdmisLeDesc(locataire.valeur(),
                        dossiers.stream().map(PatientRef::valeur).toList()).stream()
                .map(ParcoursPersistanceMappeur::vue).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SejourListeVue> sejours(LocataireId locataire, CriteresSejours criteres) {
        portee.appliquer(locataire);
        SejoursInstallationDepot.Requete requete = SejoursInstallationDepot.requete(locataire.valeur(), criteres);
        long total = liste.denombrer(requete, criteres.maintenant());
        List<SejourListeVue> elements = liste.page(requete, criteres.tri(), criteres.pagination(), criteres.maintenant()).stream()
                .map(ParcoursListeMappeur::sejour).toList();
        return new Page<>(elements, criteres.pagination().page(), criteres.pagination().taille(), total);
    }
}
