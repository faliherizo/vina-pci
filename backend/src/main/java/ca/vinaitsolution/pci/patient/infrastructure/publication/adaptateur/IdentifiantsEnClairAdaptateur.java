package ca.vinaitsolution.pci.patient.infrastructure.publication.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.patient.application.port.ChiffrementIdentifiants;
import ca.vinaitsolution.pci.patient.application.port.IdentifiantsEnClair;
import ca.vinaitsolution.pci.patient.application.vue.IdentifiantEnClairVue;
import ca.vinaitsolution.pci.patient.domaine.valeur.TypeIdentifiantRef;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.depot.IdentifiantPatientDepot;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.jpa.IdentifiantPatientJpa;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.mappeur.PatientVueMappeur;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Identifiants déchiffrés par lots (ADR 0016) ; se joint à la transaction de l'export, sous la RLS du tenant. */
@Component
public class IdentifiantsEnClairAdaptateur implements IdentifiantsEnClair {

    /** Plus petit identifiant sur les deux moteurs : le premier lot commence avant tout. */
    private static final UUID AVANT_TOUT = new UUID(0L, 0L);

    private final IdentifiantPatientDepot depot;
    private final PorteeLocataire portee;
    private final ChiffrementIdentifiants chiffrement;

    public IdentifiantsEnClairAdaptateur(IdentifiantPatientDepot depot, PorteeLocataire portee, ChiffrementIdentifiants chiffrement) {
        this.depot = depot;
        this.portee = portee;
        this.chiffrement = chiffrement;
    }

    @Override
    @Transactional(readOnly = true)
    public List<IdentifiantEnClairVue> suivants(LocataireId locataire, Optional<String> apres, int limite) {
        if (limite < 1 || limite > LOT_MAXIMAL) {
            throw new IllegalArgumentException("lot hors 1-" + LOT_MAXIMAL);
        }
        portee.appliquer(locataire);
        return depot.findByLocataireIdAndIdGreaterThanOrderByIdAsc(locataire.valeur(), apres.map(UUID::fromString).orElse(AVANT_TOUT),
                Limit.of(limite)).stream().map(ligne -> enClair(locataire, ligne)).toList();
    }

    private IdentifiantEnClairVue enClair(LocataireId locataire, IdentifiantPatientJpa ligne) {
        UUID type = ligne.typeIdentifiantId();
        String valeur = chiffrement.dechiffrer(locataire, new TypeIdentifiantRef(type), PatientVueMappeur.chiffree(ligne.valeurChiffree()));
        return new IdentifiantEnClairVue(ligne.id().toString(), ligne.patientId().toString(), type.toString(),
                Optional.ofNullable(ligne.installationId()).map(UUID::toString), valeur, ligne.creeLe());
    }
}
