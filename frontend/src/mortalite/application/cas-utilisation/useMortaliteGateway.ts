import { createContext, useContext } from "react";
import type { MortaliteGateway } from "../port/MortaliteGateway";

export const ContexteMortalite = createContext<MortaliteGateway | null>(null);

export function useMortaliteGateway(): MortaliteGateway {
  const gateway = useContext(ContexteMortalite);
  if (gateway === null) throw new Error("ContexteMortalite absent : composer l'application avec ses fournisseurs.");
  return gateway;
}
