package ca.vinaitsolution.pci.extraction.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.extraction.application.vue.CleExtractionVue;
import ca.vinaitsolution.pci.extraction.domaine.entite.CleExtraction;
import ca.vinaitsolution.pci.extraction.domaine.valeur.CleExtractionId;
import ca.vinaitsolution.pci.extraction.domaine.valeur.EmpreinteSecret;
import ca.vinaitsolution.pci.extraction.domaine.valeur.Emission;
import ca.vinaitsolution.pci.extraction.domaine.valeur.LibelleCle;
import ca.vinaitsolution.pci.extraction.domaine.valeur.Usage;
import ca.vinaitsolution.pci.extraction.infrastructure.persistance.jpa.CleExtractionJpa;

import java.util.Optional;

/** Clé d'extraction ⇄ ligne JPA. */
public final class CleExtractionPersistanceMappeur {

    private CleExtractionPersistanceMappeur() {
    }

    public static CleExtractionJpa ligne(CleExtraction cle) {
        Emission emission = cle.emission();
        CleExtractionJpa ligne = new CleExtractionJpa(new CleExtractionJpa.Cle(emission.locataire().valeur(), cle.id().valeur()),
                new CleExtractionJpa.Emission(emission.proprietaire().sujet(), emission.libelle().valeur(), cle.empreinte().valeur(),
                        emission.emiseLe(), emission.expireLe()));
        consigner(ligne, cle);
        return ligne;
    }

    private static void consigner(CleExtractionJpa ligne, CleExtraction cle) {
        ligne.consigner(cle.usage().revoqueeLe().orElse(null), cle.usage().derniereUtilisation().orElse(null));
    }

    public static CleExtraction cle(CleExtractionJpa ligne) {
        CleExtractionJpa.Emission emission = ligne.emission();
        return new CleExtraction(new CleExtractionId(ligne.id()), new Emission(new LocataireId(ligne.locataireId()),
                new Acteur(emission.proprietaire()), new LibelleCle(emission.libelle()), emission.emiseLe(), emission.expireLe()),
                new EmpreinteSecret(emission.empreinte()), new Usage(Optional.ofNullable(ligne.revoqueeLe()),
                Optional.ofNullable(ligne.derniereUtilisation())));
    }

    public static CleExtractionVue vue(CleExtractionJpa ligne) {
        CleExtractionJpa.Emission emission = ligne.emission();
        return new CleExtractionVue(ligne.id(), emission.libelle(), emission.emiseLe(), emission.expireLe(),
                Optional.ofNullable(ligne.revoqueeLe()), Optional.ofNullable(ligne.derniereUtilisation()));
    }
}
