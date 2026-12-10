package ca.vinaitsolution.pci.identite.api.dto;

import java.util.Set;

/** Nouveau nom et nouvelles permissions d'un rôle ; le code n'est pas modifiable (ST-69). */
public record RoleRedefiniDemande(String nom, Set<String> permissions) {
}
