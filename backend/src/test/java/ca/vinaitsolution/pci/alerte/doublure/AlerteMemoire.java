package ca.vinaitsolution.pci.alerte.doublure;

import ca.vinaitsolution.pci.alerte.domaine.entite.Alerte;
import ca.vinaitsolution.pci.alerte.domaine.entite.ParametresAlerte;
import ca.vinaitsolution.pci.alerte.domaine.entite.Portage;
import ca.vinaitsolution.pci.alerte.domaine.exception.AlerteIntrouvable;
import ca.vinaitsolution.pci.alerte.domaine.exception.PortageIntrouvable;
import ca.vinaitsolution.pci.alerte.domaine.port.AlerteRepository;
import ca.vinaitsolution.pci.alerte.domaine.port.ParametresAlerteRepository;
import ca.vinaitsolution.pci.alerte.domaine.port.PortageRepository;
import ca.vinaitsolution.pci.alerte.domaine.valeur.AlerteId;
import ca.vinaitsolution.pci.alerte.domaine.valeur.MouvementRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.OriginePortage;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PortageId;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Doublure en mémoire des ports du module ; mêmes contrats que les adaptateurs JPA (AlerteRepositoryContrat). */
public final class AlerteMemoire implements PortageRepository, AlerteRepository, ParametresAlerteRepository {

    private final Map<PortageId, Portage> portages = new LinkedHashMap<>();
    private final Map<AlerteId, Alerte> alertes = new LinkedHashMap<>();
    private final Map<PortageId, OriginePortage> origines = new HashMap<>();
    private final Map<LocataireId, ParametresAlerte.Designation> parametres = new HashMap<>();

    @Override
    public void ajouter(Portage portage) {
        portages.put(portage.id(), copie(portage));
    }

    @Override
    public Optional<Portage> charger(LocataireId locataire, PortageId portage) {
        return Optional.ofNullable(portages.get(portage)).filter(trouve -> trouve.locataire().equals(locataire))
                .map(AlerteMemoire::copie);
    }

    @Override
    public void mettreAJour(Portage portage) {
        charger(portage.locataire(), portage.id()).orElseThrow(PortageIntrouvable::new);
        portages.put(portage.id(), copie(portage));
    }

    @Override
    public void annoter(LocataireId locataire, PortageId portage, OriginePortage origine) {
        charger(locataire, portage).orElseThrow(PortageIntrouvable::new);
        origines.put(portage, origine);
    }

    /** Origine conservée d'un portage repris (ST-54). */
    public Optional<OriginePortage> origine(PortageId portage) {
        return Optional.ofNullable(origines.get(portage));
    }

    @Override
    public List<Portage> actifsLe(LocataireId locataire, PatientRef patient, LocalDate jour) {
        return portages.values().stream().filter(portage -> portage.locataire().equals(locataire)
                        && portage.declaration().patient().equals(patient) && portage.estActifLe(jour))
                .sorted(Comparator.comparing(portage -> portage.declaration().debut())).map(AlerteMemoire::copie).toList();
    }

    @Override
    public void ajouter(Alerte alerte) {
        alertes.put(alerte.id(), copie(alerte));
    }

    @Override
    public boolean existe(LocataireId locataire, PortageId portage, MouvementRef mouvement) {
        return alertes.values().stream().anyMatch(alerte -> alerte.locataire().equals(locataire)
                && alerte.origine().portage().equals(portage) && alerte.mouvement().sejour().equals(mouvement.sejour())
                && alerte.mouvement().moment().equals(mouvement.moment()));
    }

    @Override
    public Optional<Alerte> charger(LocataireId locataire, AlerteId alerte) {
        return Optional.ofNullable(alertes.get(alerte)).filter(trouvee -> trouvee.locataire().equals(locataire))
                .map(AlerteMemoire::copie);
    }

    @Override
    public void mettreAJour(Alerte alerte) {
        charger(alerte.locataire(), alerte.id()).orElseThrow(AlerteIntrouvable::new);
        alertes.put(alerte.id(), copie(alerte));
    }

    @Override
    public ParametresAlerte charger(LocataireId locataire) {
        return new ParametresAlerte(locataire, parametres.getOrDefault(locataire, ParametresAlerte.Designation.AUCUNE));
    }

    @Override
    public void enregistrer(ParametresAlerte courants) {
        parametres.put(courants.locataire(), courants.designation());
    }

    public List<Alerte> alertes() {
        return alertes.values().stream().map(AlerteMemoire::copie).toList();
    }

    public List<Portage> portages() {
        return portages.values().stream().map(AlerteMemoire::copie).toList();
    }

    private static Portage copie(Portage original) {
        return new Portage(original.id(), original.locataire(), original.declaration(), original.levee());
    }

    private static Alerte copie(Alerte original) {
        return new Alerte(new Alerte.Emission(original.id(), original.locataire(), original.emiseLe()), original.origine(),
                original.mouvement(), original.accuse());
    }
}
