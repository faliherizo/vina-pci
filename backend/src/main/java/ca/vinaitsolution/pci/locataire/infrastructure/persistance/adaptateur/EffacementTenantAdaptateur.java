package ca.vinaitsolution.pci.locataire.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteePlateforme;
import ca.vinaitsolution.pci.locataire.application.port.EffacementTenant;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import org.hibernate.procedure.ProcedureCall;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;
import java.util.UUID;

/**
 * Destruction par la seule routine {@code locataire.detruire_tenant} (ADR 0017), en portée plateforme. Appel de routine portable
 * (ADR 0039) : {@code select locataire.detruire_tenant(?)} sur PostgreSQL (fonction rendant un document JSON),
 * {@code {?=call …}} sur SQL Server (procédure dont le {@code SELECT} final rend le décompte) ; le dialecte choisit la syntaxe et le
 * décompte JSON est lu comme texte sur les deux moteurs.
 */
@Repository
public class EffacementTenantAdaptateur implements EffacementTenant {

    private static final TypeReference<Map<String, Long>> DECOMPTE = new TypeReference<>() {
    };

    private final EntityManager entites;
    private final PorteePlateforme portee;
    private final JsonMapper json;

    public EffacementTenantAdaptateur(EntityManager entites, PorteePlateforme portee, JsonMapper json) {
        this.entites = entites;
        this.portee = portee;
        this.json = json;
    }

    @Override
    @Transactional
    public Map<String, Long> effacer(LocataireId locataire) {
        portee.appliquer();
        ProcedureCall appel = entites.createStoredProcedureQuery("locataire.detruire_tenant").unwrap(ProcedureCall.class);
        appel.markAsFunctionCall(String.class);
        appel.registerStoredProcedureParameter(1, UUID.class, ParameterMode.IN).setParameter(1, locataire.valeur());
        return json.readValue(appel.getSingleResult().toString(), DECOMPTE);
    }
}
