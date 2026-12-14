package ca.vinaitsolution.pci.parcours.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.parcours.application.critere.CriteresReadmission;
import ca.vinaitsolution.pci.parcours.application.port.MesureReadmissions;
import ca.vinaitsolution.pci.parcours.application.vue.ReadmissionVue;
import ca.vinaitsolution.pci.parcours.application.vue.TypeAdmissionVue;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.depot.ReadmissionsDepot;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.depot.SejourDepot;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.mappeur.ReadmissionMappeur;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Réadmissions (ST-18) en HQL portable (ADR 0009, ADR 0039 ; ST-70 d), dans la portée du tenant (RLS) ; types d'admission programmés
 * passés en clés {@code systeme|code} (ST-33), types distincts lus en JPQL.
 */
@Repository
public class MesureReadmissionsAdaptateur implements MesureReadmissions {

    private final ReadmissionsDepot readmissions;
    private final PorteeLocataire portee;
    private final SejourDepot depot;

    public MesureReadmissionsAdaptateur(ReadmissionsDepot readmissions, PorteeLocataire portee, SejourDepot depot) {
        this.readmissions = readmissions;
        this.portee = portee;
        this.depot = depot;
    }

    @Override
    @Transactional(readOnly = true)
    public long sejoursIndex(LocataireId locataire, CriteresReadmission criteres) {
        portee.appliquer(locataire);
        return readmissions.sejoursIndex(locataire.valeur(), mesure(criteres));
    }

    @Override
    @Transactional(readOnly = true)
    public long readmissions(LocataireId locataire, CriteresReadmission criteres) {
        portee.appliquer(locataire);
        return readmissions.readmissions(locataire.valeur(), mesure(criteres));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReadmissionVue> detail(LocataireId locataire, CriteresReadmission criteres) {
        portee.appliquer(locataire);
        ReadmissionsDepot.Mesure mesure = mesure(criteres);
        long total = readmissions.readmissions(locataire.valeur(), mesure);
        List<ReadmissionVue> lignes = readmissions.detail(locataire.valeur(), mesure, criteres.pagination().decalage(),
                criteres.pagination().taille()).stream().map(ReadmissionMappeur::readmission).toList();
        return new Page<>(lignes, criteres.pagination().page(), criteres.pagination().taille(), total);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TypeAdmissionVue> typesAdmission(LocataireId locataire) {
        portee.appliquer(locataire);
        return depot.typesAdmission(locataire.valeur(), Limit.of(ReferentielBorne.MAXIMUM));
    }

    private static ReadmissionsDepot.Mesure mesure(CriteresReadmission criteres) {
        return new ReadmissionsDepot.Mesure(criteres.installation(), criteres.debut().atStartOfDay(),
                criteres.fin().plusDays(1).atStartOfDay(), criteres.delaiJours(), criteres.programmees().stream()
                .map(type -> type.systeme() + ReadmissionsDepot.SEPARATEUR_TYPE + type.code()).toList());
    }
}
