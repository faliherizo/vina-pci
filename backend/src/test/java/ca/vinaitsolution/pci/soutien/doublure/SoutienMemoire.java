package ca.vinaitsolution.pci.soutien.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.soutien.application.port.BilletsPlateforme;
import ca.vinaitsolution.pci.soutien.application.port.CapturesLecture;
import ca.vinaitsolution.pci.soutien.application.port.CapturesPlateforme;
import ca.vinaitsolution.pci.soutien.application.vue.CaptureStockeeVue;
import ca.vinaitsolution.pci.soutien.domaine.entite.Billet;
import ca.vinaitsolution.pci.soutien.domaine.exception.BilletIntrouvable;
import ca.vinaitsolution.pci.soutien.domaine.port.BilletRepository;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;
import ca.vinaitsolution.pci.soutien.domaine.valeur.CaptureChiffree;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.soutien.application.critere.CriteresBillets;
import ca.vinaitsolution.pci.soutien.application.port.BilletsDemandeurLecture;
import ca.vinaitsolution.pci.soutien.application.port.BilletsPlateformeLecture;
import ca.vinaitsolution.pci.soutien.application.vue.BilletVue;
import ca.vinaitsolution.pci.soutien.application.vue.MessageVue;
import ca.vinaitsolution.pci.soutien.application.vue.ResumeBilletVue;
import ca.vinaitsolution.pci.soutien.application.vue.SyntheseBilletsVue;
import ca.vinaitsolution.pci.soutien.domaine.politique.PolitiqueRetardBillet;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Jalons;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Priorite;

import java.time.Instant;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.stream.Stream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Doublure en mémoire des ports d'écriture et de capture du soutien ; respecte le même contrat que les adaptateurs. */
public class SoutienMemoire implements BilletRepository, BilletsPlateforme, CapturesLecture, CapturesPlateforme,
        BilletsDemandeurLecture, BilletsPlateformeLecture {

    private final Map<BilletId, Billet> billets = new HashMap<>();
    private final Map<BilletId, CaptureChiffree> captures = new HashMap<>();
    private final List<Consultation> consultations = new ArrayList<>();

    @Override
    public void ajouter(Billet billet, Optional<CaptureChiffree> capture) {
        billets.put(billet.id(), billet);
        capture.ifPresent(image -> captures.put(billet.id(), image));
    }

    @Override
    public Optional<Billet> charger(LocataireId locataire, BilletId id) {
        return Optional.ofNullable(billets.get(id)).filter(billet -> billet.signalement().locataire().equals(locataire));
    }

    @Override
    public Optional<Billet> charger(BilletId id) {
        return Optional.ofNullable(billets.get(id));
    }

    @Override
    public void enregistrer(Billet billet) {
        if (!billets.containsKey(billet.id())) {
            throw new BilletIntrouvable();
        }
        billets.put(billet.id(), billet);
    }

    @Override
    public Optional<CaptureStockeeVue> duDemandeur(LocataireId locataire, Acteur demandeur, BilletId billet) {
        return charger(locataire, billet).filter(trouve -> trouve.signalement().demandeur().equals(demandeur))
                .flatMap(trouve -> Optional.ofNullable(captures.get(billet))).map(image -> new CaptureStockeeVue(locataire, image));
    }

    @Override
    public Optional<CaptureStockeeVue> consulter(BilletId billet, Acteur operateur, Instant le) {
        Optional<CaptureChiffree> capture = Optional.ofNullable(captures.get(billet));
        capture.ifPresent(image -> consultations.add(new Consultation(billet, operateur, le)));
        return capture.map(image -> new CaptureStockeeVue(billets.get(billet).signalement().locataire(), image));
    }

    @Override
    public Page<ResumeBilletVue> lister(LocataireId locataire, Acteur demandeur, Pagination pagination, Instant maintenant) {
        return page(billets.values().stream().filter(billet -> estDuDemandeur(billet, locataire, demandeur))
                .sorted(Comparator.comparing((Billet billet) -> billet.signalement().creeLe()).reversed()), pagination, maintenant);
    }

    @Override
    public Optional<BilletVue> lire(LocataireId locataire, Acteur demandeur, BilletId billet, Instant maintenant) {
        return Optional.ofNullable(billets.get(billet)).filter(trouve -> estDuDemandeur(trouve, locataire, demandeur))
                .map(trouve -> vue(trouve, maintenant));
    }

    @Override
    public Page<ResumeBilletVue> lister(CriteresBillets criteres, Pagination pagination, Instant maintenant) {
        return page(billets.values().stream().filter(billet -> retenu(billet, criteres))
                .sorted(Comparator.comparing((Billet billet) -> PolitiqueRetardBillet.echeanceCourante(billet.suivi()))
                        .thenComparing(billet -> billet.id().valeur())), pagination, maintenant);
    }

    @Override
    public Optional<BilletVue> lire(BilletId billet, Instant maintenant) {
        return Optional.ofNullable(billets.get(billet)).map(trouve -> vue(trouve, maintenant));
    }

    @Override
    public SyntheseBilletsVue synthese(Instant maintenant) {
        Map<String, Long> ouverts = new LinkedHashMap<>();
        Arrays.stream(Priorite.values()).forEach(priorite -> ouverts.put(priorite.name(), billets.values().stream()
                .filter(billet -> billet.suivi().priorite() == priorite && billet.suivi().statut().estOuvert()).count()));
        return new SyntheseBilletsVue(ouverts, billets.values().stream().filter(billet -> billet.estEnRetard(maintenant)).count());
    }

    public List<Consultation> consultations() {
        return List.copyOf(consultations);
    }

    private static boolean estDuDemandeur(Billet billet, LocataireId locataire, Acteur demandeur) {
        return billet.signalement().locataire().equals(locataire) && billet.signalement().demandeur().equals(demandeur);
    }

    private static boolean retenu(Billet billet, CriteresBillets criteres) {
        return criteres.priorite().map(priorite -> priorite == billet.suivi().priorite()).orElse(true)
                && criteres.statut().map(statut -> statut == billet.suivi().statut()).orElse(true)
                && (!criteres.ouvertsSeulement() || billet.suivi().statut().estOuvert());
    }

    private static Page<ResumeBilletVue> page(Stream<Billet> tries, Pagination pagination, Instant maintenant) {
        List<Billet> tous = tries.toList();
        return new Page<>(tous.stream().skip(pagination.decalage()).limit(pagination.taille())
                .map(billet -> resume(billet, maintenant)).toList(), pagination.page(), pagination.taille(), tous.size());
    }

    private static ResumeBilletVue resume(Billet billet, Instant maintenant) {
        return new ResumeBilletVue(billet.id().valeur(), billet.signalement().locataire().valeur(),
                billet.signalement().contenu().titre().valeur(), billet.suivi().priorite().name(), billet.suivi().statut().name(),
                billet.signalement().creeLe(), PolitiqueRetardBillet.echeanceCourante(billet.suivi()), billet.estEnRetard(maintenant),
                Optional.empty());
    }

    private BilletVue vue(Billet billet, Instant maintenant) {
        Jalons jalons = billet.suivi().jalons();
        return new BilletVue(resume(billet, maintenant), billet.signalement().contenu().description().valeur(),
                billet.signalement().contenu().ecran().valeur(), billet.signalement().demandeur().sujet(),
                new BilletVue.EcheancesVue(billet.suivi().echeances().priseEnCharge(), billet.suivi().echeances().resolution(),
                        jalons.prisEnChargeLe(), jalons.resoluLe()), billet.signalement().contenu().aCapture(),
                billet.messages().stream().map(message -> new MessageVue(message.auteur().name(), message.texte().valeur(),
                        message.envoyeLe())).toList(),
                consultations.stream().filter(consultation -> consultation.billet().equals(billet.id())).map(Consultation::le).toList());
    }

    /** Trace d'une lecture de capture par l'éditeur. */
    public record Consultation(BilletId billet, Acteur operateur, Instant le) {
    }
}
