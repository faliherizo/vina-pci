package ca.vinaitsolution.pci.identite.application.validator;

import ca.vinaitsolution.pci.commun.application.validator.ErreursValidation;
import ca.vinaitsolution.pci.identite.application.port.PermissionsConnues;
import ca.vinaitsolution.pci.identite.domaine.valeur.NomRole;
import ca.vinaitsolution.pci.identite.domaine.valeur.PermissionsRole;

import java.util.Optional;
import java.util.Set;

/**
 * Règles de champ communes à la création (MT-07, CA-6) et à la redéfinition d'un rôle (ST-69) : nom, au moins une permission,
 * aucune de la console plateforme, toutes connues du logiciel. Les erreurs s'accumulent dans {@code erreurs}.
 */
final class ChampsRoleValidator {

    static final String PERMISSION_INCONNUE = "identite.role.permission-inconnue";

    private ChampsRoleValidator() {
    }

    static Optional<NomRole> nom(ErreursValidation erreurs, String nom) {
        return erreurs.champ(() -> new NomRole(nom));
    }

    static Optional<PermissionsRole> permissions(ErreursValidation erreurs, Set<String> codes, PermissionsConnues connues) {
        Optional<PermissionsRole> accordees = erreurs.champ(() -> new PermissionsRole(codes));
        accordees.filter(role -> !connues.connues().containsAll(role.codes()))
                .ifPresent(role -> erreurs.ajouter("permissions", PERMISSION_INCONNUE));
        return accordees;
    }
}
