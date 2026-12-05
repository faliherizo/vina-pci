package ca.vinaitsolution.pci.extraction.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.extraction.domaine.exception.CleExtractionDejaRevoquee;
import ca.vinaitsolution.pci.extraction.domaine.exception.CleExtractionIntrouvable;
import ca.vinaitsolution.pci.extraction.domaine.valeur.CleExtractionId;
import ca.vinaitsolution.pci.extraction.domaine.valeur.EmpreinteSecret;
import ca.vinaitsolution.pci.extraction.domaine.valeur.Emission;
import ca.vinaitsolution.pci.extraction.domaine.valeur.EtatCle;
import ca.vinaitsolution.pci.extraction.domaine.valeur.Usage;

import java.time.Instant;
import java.util.Objects;

/**
 * Clé d'extraction personnelle (ST-45, ADR 0049) : ouvre à Excel ou Power BI la lecture des flux d'extraction au nom de la personne qui
 * l'a émise, jusqu'à son échéance ou sa révocation. Seule l'empreinte du secret est conservée ; seule cette personne la révoque.
 */
public class CleExtraction {

    private final CleExtractionId id;
    private final Emission emission;
    private final EmpreinteSecret empreinte;
    private Usage usage;

    public CleExtraction(CleExtractionId id, Emission emission, EmpreinteSecret empreinte, Usage usage) {
        this.id = Objects.requireNonNull(id, "id");
        this.emission = Objects.requireNonNull(emission, "emission");
        this.empreinte = Objects.requireNonNull(empreinte, "empreinte");
        this.usage = Objects.requireNonNull(usage, "usage");
    }

    /** Clés actives qu'une personne peut détenir à la fois (OWASP API4 : ressources bornées). */
    public static final int ACTIVES_MAXIMALES = 10;

    public static CleExtraction emettre(CleExtractionId id, Emission emission, EmpreinteSecret empreinte) {
        return new CleExtraction(id, emission, empreinte, Usage.neuf());
    }

    /** L'empreinte du secret présenté est celle de la clé, et la clé est active à cet instant. */
    public boolean admet(EmpreinteSecret presentee, Instant instant) {
        return etat(instant) == EtatCle.ACTIVE && empreinte.correspond(presentee);
    }

    public void consignerUtilisation(Instant instant) {
        usage = usage.utilise(instant);
    }

    public void revoquer(Acteur auteur, Instant instant) {
        if (!emission.proprietaire().equals(auteur)) {
            throw new CleExtractionIntrouvable();
        }
        if (usage.revoqueeLe().isPresent()) {
            throw new CleExtractionDejaRevoquee();
        }
        usage = usage.revoque(instant);
    }

    public EtatCle etat(Instant instant) {
        return EtatCle.de(emission.expireLe(), usage.revoqueeLe(), instant);
    }

    public CleExtractionId id() {
        return id;
    }

    public Emission emission() {
        return emission;
    }

    public EmpreinteSecret empreinte() {
        return empreinte;
    }

    public Usage usage() {
        return usage;
    }
}
