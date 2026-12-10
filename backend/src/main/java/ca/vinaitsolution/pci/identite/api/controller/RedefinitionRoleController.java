package ca.vinaitsolution.pci.identite.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.identite.api.dto.RoleRedefiniDemande;
import ca.vinaitsolution.pci.identite.application.commande.ModifierRoleCommande;
import ca.vinaitsolution.pci.identite.application.commande.RetirerRoleCommande;
import ca.vinaitsolution.pci.identite.application.commande.gestionnaire.ModifierRoleGestionnaire;
import ca.vinaitsolution.pci.identite.application.commande.gestionnaire.RetirerRoleGestionnaire;
import ca.vinaitsolution.pci.identite.domaine.valeur.RoleId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/** Redéfinition et retrait d'un rôle du tenant (ST-69), par une personne qui ne le détient pas (ADR 0062). */
@RestController
@RequestMapping(RedefinitionRoleController.CHEMIN)
public class RedefinitionRoleController {

    static final String CHEMIN = RoleController.ACCES + "/roles/{id}";

    private final ContexteLocataire contexte;
    private final ContexteUtilisateur utilisateur;
    private final ModifierRoleGestionnaire modification;
    private final RetirerRoleGestionnaire retrait;

    public RedefinitionRoleController(ContexteLocataire contexte, ContexteUtilisateur utilisateur,
                                      ModifierRoleGestionnaire modification, RetirerRoleGestionnaire retrait) {
        this.contexte = contexte;
        this.utilisateur = utilisateur;
        this.modification = modification;
        this.retrait = retrait;
    }

    @PutMapping
    public ResponseEntity<Void> modifier(@PathVariable UUID id, @RequestBody RoleRedefiniDemande demande) {
        modification.traiter(new ModifierRoleCommande(contexte.locataireId(), utilisateur.acteur(), new RoleId(id),
                demande.nom(), demande.permissions()));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/retrait")
    public ResponseEntity<Void> retirer(@PathVariable UUID id) {
        retrait.traiter(new RetirerRoleCommande(contexte.locataireId(), new RoleId(id)));
        return ResponseEntity.noContent().build();
    }
}
