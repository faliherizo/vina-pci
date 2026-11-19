import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { violations } from "../../../test/accessibilite";
import { AlerteMemoire } from "../../../test/AlerteMemoire";
import { rendreRoute } from "../../../test/rendu";
import type { Contact, ParametresAlerte } from "../../domaine/modele/Alerte";

const valeur = (id: string, code: string) => ({ id, code, libelles: { "fr-CA": code }, estEnVigueur: true });
const PARAMETRES: ParametresAlerte = { catalogueAgentsId: "k-a", catalogueMotifsFinId: null, catalogues: [],
  agents: [valeur("g-epc", "EPC")], motifsFin: [] };
const EXPOSITION = { unite: "URG — Urgence", debut: "2026-11-02T08:00:00", fin: "2026-11-02T10:30:00", minutes: 150 };
const CONTACT: Contact = { patientId: "p-2", minutes: 150, estSuivi: false, expositions: [EXPOSITION] };
const SUIVI: Contact = { patientId: "p-3", minutes: 30, estSuivi: true, expositions: [{ ...EXPOSITION, minutes: 30 }] };

function memoire(...contacts: Contact[]): AlerteMemoire {
  const alerte = new AlerteMemoire(PARAMETRES);
  alerte.contacts = contacts;
  return alerte;
}

async function rechercher(alerte: AlerteMemoire, debut = "2026-11-01") {
  const utilisateur = userEvent.setup();
  const rendu = rendreRoute("/patients/p-1/contacts", { alerte });
  if (debut !== "") await utilisateur.type(await screen.findByLabelText("Début de la période"), debut);
  await utilisateur.type(screen.getByLabelText("Fin de la période (incluse)"), "2026-11-02");
  await utilisateur.click(screen.getByRole("button", { name: "Rechercher les contacts" }));
  return { utilisateur, ...rendu };
}

describe("PageContactsPatient", () => {
  it("liste les contacts, leur durée et leurs expositions, sans proposer un contact déjà suivi", async () => {
    // Act
    const { container } = await rechercher(memoire(CONTACT, SUIVI));

    // Assert
    const tableau = await screen.findByRole("table", { name: "Contacts trouvés" });
    expect(within(tableau).getByText("2 h 30 min")).toBeInTheDocument();
    expect(within(tableau).getAllByRole("checkbox")).toHaveLength(1);
    expect(within(tableau).getByText("Déjà suivi")).toBeInTheDocument();
    expect(screen.getByText("2 contacts trouvés.")).toBeInTheDocument();
    expect(screen.getByRole("button", { name: /^Mettre 0 contacts? sous suivi$/ })).toBeDisabled();
    expect(await violations(container)).toEqual([]);
  });

  it("transmet les critères saisis", async () => {
    // Arrange
    const alerte = memoire();

    // Act
    await rechercher(alerte);

    // Assert
    expect(await screen.findByText("Aucun contact pour cette période.")).toBeInTheDocument();
    expect(alerte.recherches).toEqual([{ debut: "2026-11-01", fin: "2026-11-02", minutesMinimales: "" }]);
  });

  it("explique une période incomplète", async () => {
    // Act
    const { container } = await rechercher(memoire(), "");

    // Assert
    expect(await screen.findByText("Indiquez un début et une fin, la fin après le début, sur au plus 90 jours.")).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("met les contacts choisis sous suivi et annonce le résultat", async () => {
    // Arrange
    const { utilisateur, container } = await rechercher(memoire(CONTACT));
    await utilisateur.click(await screen.findByRole("checkbox", { name: "Choisir le contact 1" }));
    await utilisateur.click(screen.getByRole("button", { name: "Mettre 1 contact sous suivi" }));
    const modale = screen.getByRole("dialog", { name: "Mettre 1 contact sous suivi" });
    expect(await violations(container)).toEqual([]);
    await utilisateur.selectOptions(within(modale).getByLabelText("Agent"), "g-epc");
    await utilisateur.type(within(modale).getByLabelText("Date de début"), "2026-11-02");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Confirmer la mise sous suivi" }));

    // Assert
    expect(await screen.findByText("1 contact mis sous suivi.")).toBeInTheDocument();
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
    expect(await screen.findByText("Sous suivi")).toBeInTheDocument();
  });

  it("refuse la mise sous suivi sans agent et permet de désélectionner", async () => {
    // Arrange
    const { utilisateur } = await rechercher(memoire(CONTACT));
    const choix = await screen.findByRole("checkbox", { name: "Choisir le contact 1" });
    await utilisateur.click(choix);
    await utilisateur.click(choix);
    await utilisateur.click(choix);
    await utilisateur.click(screen.getByRole("button", { name: "Mettre 1 contact sous suivi" }));

    // Act
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Confirmer la mise sous suivi" }));

    // Assert
    expect(await within(screen.getByRole("dialog")).findAllByText("Choisissez l'agent.")).not.toHaveLength(0);
  });

  it("ferme la modale sans mettre sous suivi", async () => {
    // Arrange
    const { utilisateur } = await rechercher(memoire(CONTACT));
    await utilisateur.click(await screen.findByRole("checkbox", { name: "Choisir le contact 1" }));
    await utilisateur.click(screen.getByRole("button", { name: "Mettre 1 contact sous suivi" }));

    // Act
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Fermer" }));

    // Assert
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
    expect(screen.getByText("1 contact trouvé.")).toBeInTheDocument();
  });

  it("pagine une longue liste de contacts", async () => {
    // Arrange
    const nombreux = Array.from({ length: 11 }, (_, rang) => ({ ...CONTACT, patientId: `p-${String(rang + 10)}` }));
    const { utilisateur } = await rechercher(memoire(...nombreux));
    await screen.findByRole("table", { name: "Contacts trouvés" });

    // Act
    await utilisateur.click(screen.getByRole("button", { name: "Page suivante" }));

    // Assert
    expect(within(screen.getByRole("table", { name: "Contacts trouvés" })).getAllByRole("row")).toHaveLength(2);
  });

  it("signale l'échec de lecture des paramètres", async () => {
    // Arrange
    const alerte = memoire();
    alerte.lireParametres = () => Promise.reject(new Error("panne"));

    // Act
    rendreRoute("/patients/p-1/contacts", { alerte });

    // Assert
    expect(await screen.findByRole("alert")).toBeInTheDocument();
  });
});
