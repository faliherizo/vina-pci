package ca.vinaitsolution.pci.patient.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.patient.application.port.NomsEnClair;
import ca.vinaitsolution.pci.patient.application.vue.NomEnClairVue;
import ca.vinaitsolution.pci.patient.domaine.valeur.NomPatient;
import ca.vinaitsolution.pci.patient.domaine.valeur.NomProtege;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.depot.PatientDepot;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.jpa.PatientJpa;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Base64;
import java.util.List;

/** Migration des noms en clair (ADR 0040) en Spring Data JPA : lot ordonné par identifiant, écriture par l'entité. */
@Repository
public class NomsEnClairAdaptateur implements NomsEnClair {

    private final PatientDepot depot;
    private final PorteeLocataire portee;

    public NomsEnClairAdaptateur(PatientDepot depot, PorteeLocataire portee) {
        this.depot = depot;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public List<NomEnClairVue> lot(LocataireId locataire, int taille) {
        portee.appliquer(locataire);
        return depot.nomsEnClair(locataire.valeur(), PageRequest.of(0, taille)).stream()
                .map(ligne -> new NomEnClairVue(new PatientId(ligne.id()), new NomPatient(ligne.nom(), ligne.prenom())))
                .toList();
    }

    @Override
    @Transactional
    public void proteger(LocataireId locataire, PatientId patient, NomProtege nom) {
        portee.appliquer(locataire);
        Base64.Decoder base64 = Base64.getDecoder();
        depot.findById(new PatientJpa.Cle(locataire.valeur(), patient.valeur()))
                .ifPresent(ligne -> ligne.proteger(new PatientJpa.FormeProtegee(base64.decode(nom.nom().encodee()),
                        base64.decode(nom.prenom().encodee()), base64.decode(nom.empreinteNom().encodee()))));
    }
}
