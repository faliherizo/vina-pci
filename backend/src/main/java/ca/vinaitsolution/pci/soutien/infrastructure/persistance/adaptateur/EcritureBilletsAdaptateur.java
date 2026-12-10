package ca.vinaitsolution.pci.soutien.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.soutien.domaine.entite.Billet;
import ca.vinaitsolution.pci.soutien.domaine.exception.BilletIntrouvable;
import ca.vinaitsolution.pci.soutien.infrastructure.persistance.depot.BilletDepot;
import ca.vinaitsolution.pci.soutien.infrastructure.persistance.depot.MessageBilletDepot;
import ca.vinaitsolution.pci.soutien.infrastructure.persistance.jpa.BilletJpa;
import ca.vinaitsolution.pci.soutien.infrastructure.persistance.jpa.MessageBilletJpa;
import ca.vinaitsolution.pci.soutien.infrastructure.persistance.mappeur.SoutienPersistanceMappeur;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Chargement et enregistrement d'un billet, partagés par le côté tenant et le côté plateforme ; l'appelant a déjà ouvert la
 * transaction et posé la portée. Le signalement et les messages existants ne changent jamais.
 */
@Component
public class EcritureBilletsAdaptateur {

    private final BilletDepot billets;
    private final MessageBilletDepot messages;
    private final EntityManager entites;

    public EcritureBilletsAdaptateur(BilletDepot billets, MessageBilletDepot messages, EntityManager entites) {
        this.billets = billets;
        this.messages = messages;
        this.entites = entites;
    }

    Optional<Billet> charger(Optional<BilletJpa> trouve) {
        return trouve.map(billet -> SoutienPersistanceMappeur.billet(billet,
                messages.findByLocataireIdAndBilletIdOrderByEnvoyeLeAscIdAsc(billet.locataireId(), billet.id())));
    }

    void ajouter(Billet billet) {
        entites.persist(new BilletJpa(billet));
    }

    void enregistrer(Billet billet) {
        UUID locataire = billet.signalement().locataire().valeur();
        BilletJpa existant = billets.findByLocataireIdAndId(locataire, billet.id().valeur()).orElseThrow(BilletIntrouvable::new);
        existant.appliquer(billet);
        Set<UUID> connus = messages.findByLocataireIdAndBilletIdOrderByEnvoyeLeAscIdAsc(locataire, billet.id().valeur()).stream()
                .map(MessageBilletJpa::id).collect(Collectors.toSet());
        billet.messages().stream().filter(message -> !connus.contains(message.id()))
                .forEach(message -> entites.persist(new MessageBilletJpa(billet.signalement().locataire(), billet.id(), message)));
    }
}
