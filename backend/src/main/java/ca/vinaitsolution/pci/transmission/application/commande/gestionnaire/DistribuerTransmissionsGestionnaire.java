package ca.vinaitsolution.pci.transmission.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.PublicateurEvenements;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.port.DonneesDeclarationPatient;
import ca.vinaitsolution.pci.patient.application.vue.DonneesDeclarationVue;
import ca.vinaitsolution.pci.transmission.application.commande.DistribuerTransmissionsCommande;
import ca.vinaitsolution.pci.transmission.application.port.CanalTransmission;
import ca.vinaitsolution.pci.transmission.domaine.entite.Designation;
import ca.vinaitsolution.pci.transmission.domaine.entite.Transmission;
import ca.vinaitsolution.pci.transmission.domaine.evenement.DonneesPatientTransmises;
import ca.vinaitsolution.pci.transmission.domaine.port.DesignationRepository;
import ca.vinaitsolution.pci.transmission.domaine.port.TransmissionRepository;
import ca.vinaitsolution.pci.transmission.domaine.valeur.Charge;
import ca.vinaitsolution.pci.transmission.domaine.valeur.PatientTransmis;
import ca.vinaitsolution.pci.transmission.domaine.valeur.StatutTransmission;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Distribue un lot de transmissions échues du tenant (ST-07 a, règle 3, CA-2) : chaque issue du canal fixe la suite. Les données du
 * patient sont lues au moment de l'envoi vers une destination configurée (ST-07 c, règle 2) ; incomplètes, la transmission passe en exception sans appel ; complètes,
 * leur divulgation est consignée avant l'envoi. En mode manuel (ST-76), une déclaration SI-SPIN passe « à saisir » sans rien lire ni
 * envoyer ; revenu au mode automatique, les déclarations encore à saisir sont reprises avant le lot.
 */
public class DistribuerTransmissionsGestionnaire {

    public static final int LOT = 50;
    static final String REFUS_SANS_MOTIF = "refus-sans-motif";
    public static final String DONNEES_INCOMPLETES = "transmission.donnees-patient-incompletes";

    private final TransmissionRepository transmissions;
    private final CanalTransmission canal;
    private final DonneesDeclarationPatient patients;
    private final Services services;

    /** Horloge, publication de la divulgation (journal de consultation) et désignation du tenant (mode manuel, ST-76). */
    public record Services(Horloge horloge, PublicateurEvenements publicateur, DesignationRepository designations) {
    }

    public DistribuerTransmissionsGestionnaire(TransmissionRepository transmissions, CanalTransmission canal,
                                               DonneesDeclarationPatient patients, Services services) {
        this.transmissions = transmissions;
        this.canal = canal;
        this.patients = patients;
        this.services = services;
    }

    public int traiter(DistribuerTransmissionsCommande commande) {
        Designation designation = services.designations().charger(commande.locataire());
        if (!designation.declarationsManuelles()) {
            reprendre(transmissions.aSaisir(commande.locataire(), LOT));
        }
        List<Transmission> lot = transmissions.aDistribuer(commande.locataire(), services.horloge().maintenant(), LOT);
        lot.forEach(transmission -> distribuer(transmission, designation));
        return lot.size();
    }

    private void reprendre(List<Transmission> aSaisir) {
        aSaisir.forEach(transmission -> {
            transmission.reprendre(services.horloge().maintenant());
            transmissions.mettreAJourSiEncore(transmission, StatutTransmission.A_SAISIR);
        });
    }

    private void distribuer(Transmission transmission, Designation designation) {
        if (designation.aSaisirALaMain(transmission.identite().destination())) {
            transmission.aSaisir(services.horloge().maintenant());
            transmissions.mettreAJour(transmission);
            return;
        }
        String destination = transmission.identite().destination().name();
        if (!canal.estConfiguree(destination)) {
            transmission.nonConfiguree(services.horloge().maintenant());
            transmissions.mettreAJour(transmission);
            return;
        }
        Optional<PatientTransmis> patient = patient(transmission.identite().locataire(), transmission.identite().charge());
        if (patient.isEmpty()) {
            transmission.refusee(DONNEES_INCOMPLETES, services.horloge().maintenant());
            transmissions.mettreAJour(transmission);
            return;
        }
        services.publicateur().publier(new DonneesPatientTransmises(transmission.identite().locataire(),
                transmission.identite().charge().patient().orElseThrow(), transmission.identite().id().valeur(), destination));
        appliquer(transmission, canal.envoyer(destination, transmission.identite().charge(), patient.get()));
    }

    /** Dossier, date de naissance et sexe, tous connus ; sinon vide (patient absent de la charge, inconnu ou incomplet). */
    private Optional<PatientTransmis> patient(LocataireId locataire, Charge charge) {
        return charge.patient().flatMap(patient -> patients.donnees(locataire, patient.toString(),
                        charge.installation().map(UUID::toString)))
                .flatMap(DistribuerTransmissionsGestionnaire::complet);
    }

    private static Optional<PatientTransmis> complet(DonneesDeclarationVue donnees) {
        return donnees.dossier().flatMap(dossier -> donnees.sexe().map(sexe -> new PatientTransmis(dossier, donnees.dateNaissance(), sexe)));
    }

    private void appliquer(Transmission transmission, CanalTransmission.Resultat resultat) {
        Instant maintenant = services.horloge().maintenant();
        switch (resultat.issue()) {
            case ACCEPTEE -> transmission.transmise(maintenant);
            case INDISPONIBLE -> transmission.indisponible(maintenant);
            case NON_CONFIGUREE -> transmission.nonConfiguree(maintenant);
            case REFUSEE -> transmission.refusee(resultat.motif().orElse(REFUS_SANS_MOTIF), maintenant);
        }
        transmissions.mettreAJour(transmission);
    }
}
