package ca.vinaitsolution.pci.patient.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.List;

/**
 * Port publié aux modules qui lisent des données « par patient » (ST-38 b, ADR 0047) : les dossiers à réunir dans la vue consolidée
 * d'un dossier. Types neutres seulement : les dossiers sont désignés par leur UUID textuel.
 */
public interface EquivalencesPatients {

    /**
     * Le dossier demandé, en tête, puis chaque dossier qu'il a absorbé par une fusion active, chaînage compris ; jamais son
     * survivant. Un dossier sans fusion, inconnu ou d'un autre tenant ne réunit que lui-même.
     */
    List<String> dossiersReunis(LocataireId locataire, String patient);
}
