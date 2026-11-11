package ca.vinaitsolution.pci.identite.infrastructure.securite.adaptateur;

import ca.vinaitsolution.pci.commun.infrastructure.securite.ReglesAcces;
import ca.vinaitsolution.pci.identite.application.port.PermissionsConnues;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Catalogue des permissions : celles que chaque module déclare avec ses règles d'accès (ouvert/fermé). */
@Component
public class PermissionsConnuesAdaptateur implements PermissionsConnues {

    private final Set<String> connues;

    public PermissionsConnuesAdaptateur(List<ReglesAcces> regles) {
        this.connues = regles.stream().flatMap(regle -> regle.permissions().stream()).collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public Set<String> connues() {
        return connues;
    }
}
