package ca.vinaitsolution.pci.patient.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.vue.NomEnClairVue;
import ca.vinaitsolution.pci.patient.domaine.valeur.NomProtege;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;

import java.util.List;

/** Noms écrits en clair avant l'ADR 0040 : lecture par lots, remplacement par la forme protégée (colonnes en clair vidées). */
public interface NomsEnClair {

    /** Au plus {@code taille} patients du tenant dont le nom est encore en clair, ordre stable. */
    List<NomEnClairVue> lot(LocataireId locataire, int taille);

    /** Écrit la forme protégée et efface le nom en clair, en une seule écriture. */
    void proteger(LocataireId locataire, PatientId patient, NomProtege nom);
}
