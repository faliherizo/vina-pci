package ca.vinaitsolution.pci.soutien.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteePlateforme;
import ca.vinaitsolution.pci.soutien.application.port.CapturesPlateforme;
import ca.vinaitsolution.pci.soutien.application.vue.CaptureStockeeVue;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;
import ca.vinaitsolution.pci.soutien.infrastructure.persistance.depot.CaptureBilletDepot;
import ca.vinaitsolution.pci.soutien.infrastructure.persistance.jpa.CaptureBilletJpa;
import ca.vinaitsolution.pci.soutien.infrastructure.persistance.jpa.ConsultationCaptureJpa;
import ca.vinaitsolution.pci.soutien.infrastructure.persistance.mappeur.SoutienPersistanceMappeur;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

/**
 * Capture lue par le soutien de l'éditeur, en portée plateforme (ADR 0060) : la consultation est consignée dans la même
 * transaction, avant que la capture ne soit rendue ; si la trace échoue, rien n'est rendu.
 */
@Repository
public class CapturesPlateformeAdaptateur implements CapturesPlateforme {

    private final CaptureBilletDepot captures;
    private final EntityManager entites;
    private final PorteePlateforme portee;
    private final GenerateurIdentifiant identifiants;

    public CapturesPlateformeAdaptateur(CaptureBilletDepot captures, EntityManager entites, PorteePlateforme portee,
                                        GenerateurIdentifiant identifiants) {
        this.captures = captures;
        this.entites = entites;
        this.portee = portee;
        this.identifiants = identifiants;
    }

    @Override
    @Transactional
    public Optional<CaptureStockeeVue> consulter(BilletId billet, Acteur operateur, Instant le) {
        portee.appliquer();
        Optional<CaptureBilletJpa> capture = captures.findById(billet.valeur());
        capture.ifPresent(trouvee -> {
            entites.persist(new ConsultationCaptureJpa(new ConsultationCaptureJpa.Trace(identifiants.nouveau(),
                    trouvee.locataireId(), billet.valeur(), operateur.sujet(), le)));
            entites.flush();
        });
        return capture.map(SoutienPersistanceMappeur::capture);
    }
}
