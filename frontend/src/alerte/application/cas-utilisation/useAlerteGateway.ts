import { createContext, useContext } from "react";
import type { AlerteGateway } from "../port/AlerteGateway";

export const ContexteAlerte = createContext<AlerteGateway | null>(null);

export function useAlerteGateway(): AlerteGateway {
  const gateway = useContext(ContexteAlerte);
  if (gateway === null) throw new Error("ContexteAlerte absent : composer l'application avec ses fournisseurs.");
  return gateway;
}
