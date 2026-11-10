import { createContext, useContext } from "react";
import type { FournisseurJeton } from "../port/FournisseurJeton";

export const ContexteSession = createContext<FournisseurJeton | null>(null);

/** Session courante ; les clés de cache l'incluent pour qu'aucune donnée ne passe d'un tenant à l'autre. */
export function useSession(): FournisseurJeton {
  const session = useContext(ContexteSession);
  if (session === null) throw new Error("ContexteSession absent : composer l'application avec ses fournisseurs.");
  return session;
}
