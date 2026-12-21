import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { act, renderHook, waitFor } from "@testing-library/react";
import type { ReactNode } from "react";
import { describe, expect, it } from "vitest";
import { ContexteSession } from "../commun/application/cas-utilisation/useSession";
import { EvenementMemoire } from "./EvenementMemoire";
import { sessionLocataire } from "./rendu";
import type { CriteresRapport } from "../evenement/domaine/modele/Evenement";
import { clesEvenement } from "../evenement/application/cle/clesEvenement";
import { ContexteEvenement } from "../evenement/application/cas-utilisation/useEvenementGateway";
import { useDesignerAlertes, useRapportEvenements, useSaisirEvenement } from "../evenement/application/cas-utilisation/useEvenements";

const COMPLETS: CriteresRapport = { formulaireId: "f-dacd", champ: "issue", installationId: "i-hull", debut: "", fin: "", page: 1 };

function composer(evenement: EvenementMemoire) {
  const client = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  const session = sessionLocataire();
  const enveloppe = ({ children }: { readonly children: ReactNode }) => (
    <QueryClientProvider client={client}>
      <ContexteSession.Provider value={session}>
        <ContexteEvenement.Provider value={evenement}>{children}</ContexteEvenement.Provider>
      </ContexteSession.Provider>
    </QueryClientProvider>
  );
  return { client, enveloppe, locataire: session.locataire() };
}

describe("useEvenements (ST-19, ST-23)", () => {
  it("interroge le serveur dès que formulaire, champ et installation sont choisis", async () => {
    // Arrange
    const evenement = new EvenementMemoire();
    const { enveloppe } = composer(evenement);

    // Act
    const { result } = renderHook(() => useRapportEvenements(COMPLETS), { wrapper: enveloppe });

    // Assert
    await waitFor(() => { expect(result.current.isSuccess).toBe(true); });
    expect(evenement.demandesRapport).toEqual([COMPLETS]);
  });

  it.each([["formulaire", { formulaireId: "" }], ["champ", { champ: "" }], ["installation", { installationId: "" }]])(
    "n'interroge pas le serveur sans %s choisi", async (_manquant, vide) => {
      // Arrange
      const evenement = new EvenementMemoire();
      const { enveloppe } = composer(evenement);

      // Act
      const { result } = renderHook(() => useRapportEvenements({ ...COMPLETS, ...vide }), { wrapper: enveloppe });

      // Assert
      await waitFor(() => { expect(result.current.fetchStatus).toBe("idle"); });
      expect(evenement.demandesRapport).toEqual([]);
    });

  it("relit les formulaires d'alerte du tenant après leur désignation", async () => {
    // Arrange
    const evenement = new EvenementMemoire();
    const { client, enveloppe, locataire } = composer(evenement);
    client.setQueryData(clesEvenement.alertes(locataire), []);
    client.setQueryData(clesEvenement.formulaires(locataire), []);
    const { result } = renderHook(() => useDesignerAlertes(), { wrapper: enveloppe });

    // Act
    await act(() => result.current.mutateAsync([]));

    // Assert
    expect(client.getQueryState(clesEvenement.alertes(locataire))?.isInvalidated).toBe(true);
    expect(client.getQueryState(clesEvenement.formulaires(locataire))?.isInvalidated).toBe(false);
  });

  it("relit tous les événements du tenant après une saisie", async () => {
    // Arrange
    const evenement = new EvenementMemoire();
    const { client, enveloppe, locataire } = composer(evenement);
    client.setQueryData(clesEvenement.formulaires(locataire), []);
    client.setQueryData(["autre-module", locataire], []);
    const { result } = renderHook(() => useSaisirEvenement("p-1"), { wrapper: enveloppe });

    // Act
    await act(() => result.current.mutateAsync({ formulaireId: "f", installationId: "i", moment: "2026-11-10T08:00", valeurs: {} }));

    // Assert
    expect(client.getQueryState(clesEvenement.formulaires(locataire))?.isInvalidated).toBe(true);
    expect(client.getQueryState(["autre-module", locataire])?.isInvalidated).toBe(false);
  });
});
