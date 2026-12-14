package ca.vinaitsolution.pci.audit.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.audit.application.vue.EntreeJournalVue;
import ca.vinaitsolution.pci.audit.domaine.entite.EntreeJournalConfiguration;
import ca.vinaitsolution.pci.audit.domaine.valeur.Modification;
import ca.vinaitsolution.pci.audit.infrastructure.persistance.jpa.EntreeJournalConfigurationJpa;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.SortedMap;
import java.util.TreeMap;

/** Entrée du journal ⇄ enregistrement JPA ; contenu aplati ⇄ objet JSON {chemin: valeur}. */
@Component
public class AuditPersistanceMappeur {

    private static final TypeReference<TreeMap<String, String>> CONTENU = new TypeReference<>() {
    };

    private final JsonMapper json;

    public AuditPersistanceMappeur(JsonMapper json) {
        this.json = json;
    }

    public EntreeJournalConfigurationJpa versJpa(EntreeJournalConfiguration entree) {
        Modification modification = entree.modification();
        return new EntreeJournalConfigurationJpa(new EntreeJournalConfigurationJpa.Cle(entree.locataire().valeur(), entree.rang()),
                new EntreeJournalConfigurationJpa.Champs(entree.horodatage(), modification.acteur(), modification.domaine().code(),
                        modification.domaine().famille()),
                new EntreeJournalConfigurationJpa.Suite(modification.objet(), entree.version(), json.writeValueAsString(modification.contenu()),
                        entree.chainage().precedente(), entree.chainage().empreinte()));
    }

    public SortedMap<String, String> contenu(String texte) {
        return json.readValue(texte, CONTENU);
    }

    public EntreeJournalVue vue(EntreeJournalConfigurationJpa ligne) {
        EntreeJournalConfigurationJpa.Champs champs = ligne.champs();
        EntreeJournalConfigurationJpa.Suite suite = ligne.suite();
        return new EntreeJournalVue(ligne.cle().rang(), champs.horodatage(), champs.acteur(), champs.domaine(), suite.objet(),
                suite.version(), contenu(suite.contenu()), new EntreeJournalVue.Chainage(suite.empreintePrecedente(), suite.empreinte()));
    }
}
