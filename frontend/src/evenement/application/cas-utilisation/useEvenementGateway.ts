import { createContext, useContext } from "react";
import type { EvenementGateway } from "../port/EvenementGateway";

export const ContexteEvenement = createContext<EvenementGateway | null>(null);

export function useEvenementGateway(): EvenementGateway {
  const gateway = useContext(ContexteEvenement);
  if (gateway === null) throw new Error("ContexteEvenement absent : composer l'application avec ses fournisseurs.");
  return gateway;
}
