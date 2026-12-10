package ca.vinaitsolution.pci.soutien.application.port;

import ca.vinaitsolution.pci.commun.application.annotation.RegistrePlateforme;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.soutien.application.vue.CaptureStockeeVue;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;

import java.time.Instant;
import java.util.Optional;

/** Capture lue par le soutien de l'éditeur (ADR 0060) : chaque lecture est consignée avant que la capture ne soit rendue. */
@RegistrePlateforme
public interface CapturesPlateforme {

    Optional<CaptureStockeeVue> consulter(BilletId billet, Acteur operateur, Instant le);
}
