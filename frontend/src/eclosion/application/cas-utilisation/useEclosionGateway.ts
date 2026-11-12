import { createContext, useContext } from "react";
import type { EclosionGateway } from "../port/EclosionGateway";

export const ContexteEclosion = createContext<EclosionGateway | null>(null);

export function useEclosionGateway(): EclosionGateway {
  const gateway = useContext(ContexteEclosion);
  if (gateway === null) throw new Error("ContexteEclosion absent : composer l'application avec ses fournisseurs.");
  return gateway;
}
