package ca.vinaitsolution.pci.eclosion.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.eclosion.domaine.entite.Eclosion;
import ca.vinaitsolution.pci.eclosion.domaine.entite.ParametresEclosion;
import ca.vinaitsolution.pci.eclosion.domaine.exception.EclosionIntrouvable;
import ca.vinaitsolution.pci.eclosion.domaine.exception.EclosionModifieeEntreTemps;
import ca.vinaitsolution.pci.eclosion.domaine.exception.NumeroDejaUtilise;
import ca.vinaitsolution.pci.eclosion.domaine.port.EclosionRepository;
import ca.vinaitsolution.pci.eclosion.domaine.port.ParametresEclosionRepository;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.CasRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.EclosionId;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.NumeroEclosion;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/** Doublure en mémoire des ports du module ; mêmes contrats que les adaptateurs JPA (EclosionRepositoryContrat). */
public final class EclosionMemoire implements EclosionRepository, ParametresEclosionRepository {

    private final Map<EclosionId, Eclosion> eclosions = new LinkedHashMap<>();
    private final Map<LocataireId, ParametresEclosion> parametres = new HashMap<>();

    @Override
    public void ajouter(Eclosion eclosion) {
        if (numeroUtilise(eclosion.locataire(), eclosion.ouverture().numero())) {
            throw new NumeroDejaUtilise();
        }
        eclosions.put(eclosion.id(), copie(eclosion));
    }

    @Override
    public Optional<Eclosion> charger(LocataireId locataire, EclosionId eclosion) {
        return Optional.ofNullable(eclosions.get(eclosion)).filter(trouvee -> trouvee.locataire().equals(locataire))
                .map(EclosionMemoire::copie);
    }

    @Override
    public void mettreAJour(Eclosion eclosion) {
        Eclosion stockee = charger(eclosion.locataire(), eclosion.id()).orElseThrow(EclosionIntrouvable::new);
        if (stockee.suivi().version() != eclosion.versionLue()) {
            throw new EclosionModifieeEntreTemps();
        }
        eclosions.put(eclosion.id(), copie(eclosion));
    }

    @Override
    public boolean numeroUtilise(LocataireId locataire, NumeroEclosion numero) {
        return eclosions.values().stream().anyMatch(eclosion -> eclosion.locataire().equals(locataire)
                && eclosion.ouverture().numero().equals(numero));
    }

    @Override
    public boolean existe(LocataireId locataire, NumeroEclosion numero, LocalDate debut) {
        return eclosions.values().stream().anyMatch(eclosion -> eclosion.locataire().equals(locataire)
                && eclosion.ouverture().numero().equals(numero) && eclosion.ouverture().debut().equals(debut));
    }

    @Override
    public Set<CasRef> rattaches(LocataireId locataire, Set<CasRef> cas) {
        return eclosions.values().stream().filter(eclosion -> eclosion.locataire().equals(locataire))
                .flatMap(eclosion -> eclosion.cas().stream()).filter(cas::contains).collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public ParametresEclosion charger(LocataireId locataire) {
        return Optional.ofNullable(parametres.get(locataire))
                .map(stockes -> new ParametresEclosion(locataire, stockes.designation(), stockes.regles()))
                .orElseGet(() -> ParametresEclosion.initiaux(locataire));
    }

    @Override
    public void enregistrer(ParametresEclosion courants) {
        parametres.put(courants.locataire(), new ParametresEclosion(courants.locataire(), courants.designation(), courants.regles()));
    }

    public List<Eclosion> eclosions() {
        return eclosions.values().stream().map(EclosionMemoire::copie).toList();
    }

    private static Eclosion copie(Eclosion original) {
        return new Eclosion(new Eclosion.Identite(original.id(), original.locataire()), original.ouverture(), original.perimetre(),
                original.suivi());
    }
}
