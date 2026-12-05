package ca.vinaitsolution.pci.extraction.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.extraction.domaine.entite.CleExtraction;
import ca.vinaitsolution.pci.extraction.domaine.valeur.CleExtractionId;
import ca.vinaitsolution.pci.extraction.domaine.valeur.EmpreinteSecret;
import ca.vinaitsolution.pci.extraction.domaine.valeur.Emission;
import ca.vinaitsolution.pci.extraction.domaine.valeur.LibelleCle;
import ca.vinaitsolution.pci.extraction.domaine.valeur.SecretCle;

import java.time.Instant;
import java.util.UUID;

/** Clés d'extraction fictives des tests (ST-45). */
public final class ExtractionFabrique {

    public static final Instant EMISE = Instant.parse("2026-12-01T14:00:00Z");
    public static final Instant ECHEANCE = Instant.parse("2026-12-31T14:00:00Z");
    public static final Acteur ANALYSTE = new Acteur("analyste-1");
    public static final Acteur COLLEGUE = new Acteur("analyste-2");
    public static final SecretCle SECRET = new SecretCle("secret-fictif-de-quarante-trois-caracteres-x");
    public static final EmpreinteSecret EMPREINTE = new GenerateurSecretFixe().empreinte(SECRET);

    private ExtractionFabrique() {
    }

    public static CleExtraction cle(LocataireId locataire, Acteur proprietaire) {
        return CleExtraction.emettre(new CleExtractionId(UUID.randomUUID()),
                new Emission(locataire, proprietaire, new LibelleCle("Classeur des taux"), EMISE, ECHEANCE), EMPREINTE);
    }

    public static CleExtraction cle(LocataireId locataire) {
        return cle(locataire, ANALYSTE);
    }
}
