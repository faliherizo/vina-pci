package ca.vinaitsolution.pci.eclosion.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.eclosion.api.dto.SignalReponse;
import ca.vinaitsolution.pci.eclosion.api.mappeur.EclosionMappeur;
import ca.vinaitsolution.pci.eclosion.application.requete.ListerSignauxRequete;
import ca.vinaitsolution.pci.eclosion.application.requete.gestionnaire.ListerSignauxGestionnaire;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Signaux de regroupement à investiguer (ST-06, CA-1) : calculés à la lecture, jamais transformés en éclosion. */
@RestController
public class SignalEclosionController {

    private final ContexteLocataire contexte;
    private final ListerSignauxGestionnaire signaux;
    private final Horloge horloge;

    public SignalEclosionController(ContexteLocataire contexte, ListerSignauxGestionnaire signaux, Horloge horloge) {
        this.contexte = contexte;
        this.signaux = signaux;
        this.horloge = horloge;
    }

    @GetMapping(EclosionController.CHEMIN + "/signaux")
    public List<SignalReponse> lister() {
        return EclosionMappeur.signaux(signaux.traiter(new ListerSignauxRequete(contexte.locataireId(), horloge.aujourdhui())));
    }
}
