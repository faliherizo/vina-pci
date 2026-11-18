package ca.vinaitsolution.pci.locataire.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteePlateforme;
import ca.vinaitsolution.pci.locataire.application.port.ModulesLocataireLecture;
import ca.vinaitsolution.pci.locataire.domaine.entite.ModulesLocataire;
import ca.vinaitsolution.pci.locataire.domaine.port.ModulesLocataireRepository;
import ca.vinaitsolution.pci.locataire.domaine.valeur.CodeModule;
import ca.vinaitsolution.pci.locataire.infrastructure.persistance.mappeur.ListeModulesMappeur;
import ca.vinaitsolution.pci.locataire.infrastructure.persistance.sql.LocataireSql;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/** Modules désactivés dans la colonne {@code modules_inactifs} du registre des tenants, en portée plateforme (ADR 0011, ADR 0019). */
@Repository
public class ModulesLocataireRepositoryAdaptateur implements ModulesLocataireRepository, ModulesLocataireLecture {

    private final JdbcClient jdbc;
    private final PorteePlateforme portee;

    public ModulesLocataireRepositoryAdaptateur(JdbcClient jdbc, PorteePlateforme portee) {
        this.jdbc = jdbc;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ModulesLocataire> charger(LocataireId locataire) {
        return inactifs(locataire).map(codes -> new ModulesLocataire(locataire,
                codes.stream().map(CodeModule::new).collect(Collectors.toSet())));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Set<String>> inactifs(LocataireId locataire) {
        portee.appliquer();
        return jdbc.sql(LocataireSql.MODULES_INACTIFS).param("id", locataire.valeur()).query(String.class).optional()
                .map(ListeModulesMappeur::codes);
    }

    @Override
    @Transactional
    public void enregistrer(ModulesLocataire modules) {
        portee.appliquer();
        jdbc.sql(LocataireSql.ENREGISTRER_MODULES_INACTIFS).param("id", modules.locataire().valeur())
                .param("inactifs", ListeModulesMappeur.liste(modules.inactifs().stream().map(CodeModule::valeur).toList()))
                .update();
    }
}
