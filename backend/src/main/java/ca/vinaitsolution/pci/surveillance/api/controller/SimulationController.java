package ca.vinaitsolution.pci.surveillance.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.surveillance.api.dto.SimulationReponse;
import ca.vinaitsolution.pci.surveillance.application.requete.SimulerVersionRequete;
import ca.vinaitsolution.pci.surveillance.application.requete.gestionnaire.SimulerVersionGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.vue.SimulationVue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/** Simulation d'une version sur les résultats déjà reçus (ST-03, CA-3) : aucun cas créé. */
@RestController
public class SimulationController {

    private final ContexteLocataire contexte;
    private final SimulerVersionGestionnaire simulation;

    public SimulationController(ContexteLocataire contexte, SimulerVersionGestionnaire simulation) {
        this.contexte = contexte;
        this.simulation = simulation;
    }

    @GetMapping("/api/v1/surveillance/definitions/{id}/versions/{numero}/simulation")
    public SimulationReponse simuler(@PathVariable UUID id, @PathVariable int numero,
                                     @RequestParam(defaultValue = "90") int jours) {
        SimulationVue vue = simulation.traiter(new SimulerVersionRequete(contexte.locataireId(), id, numero, jours));
        return new SimulationReponse(vue.resultatsEvalues(), vue.candidats(), vue.estTronquee());
    }
}
