package ca.vinaitsolution.pci.patient.application.commande.gestionnaire;

import ca.vinaitsolution.pci.patient.application.commande.ChiffrerNomsEnClairCommande;
import ca.vinaitsolution.pci.patient.application.port.ChiffrementNoms;
import ca.vinaitsolution.pci.patient.application.port.NomsEnClair;
import ca.vinaitsolution.pci.patient.application.vue.NomEnClairVue;

import java.util.List;

/**
 * Migration des noms écrits avant l'ADR 0040 : chaque nom du lot est chiffré, avec son empreinte, et sa forme en clair effacée.
 * Idempotente : un patient déjà protégé ne figure plus dans un lot. Renvoie le nombre de patients traités.
 */
public class ChiffrerNomsEnClairGestionnaire {

    private final NomsEnClair enClair;
    private final ChiffrementNoms chiffrement;

    public ChiffrerNomsEnClairGestionnaire(NomsEnClair enClair, ChiffrementNoms chiffrement) {
        this.enClair = enClair;
        this.chiffrement = chiffrement;
    }

    public int traiter(ChiffrerNomsEnClairCommande commande) {
        List<NomEnClairVue> lot = enClair.lot(commande.locataire(), commande.taille());
        lot.forEach(patient -> enClair.proteger(commande.locataire(), patient.patient(),
                chiffrement.proteger(commande.locataire(), patient.patient(), patient.nom())));
        return lot.size();
    }
}
