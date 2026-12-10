import { createContext, useContext } from "react";
import type { CaptureEcran } from "../port/CaptureEcran";

export const ContexteCaptureEcran = createContext<CaptureEcran | null>(null);

export function useCaptureEcran(): CaptureEcran {
  const capture = useContext(ContexteCaptureEcran);
  if (capture === null) throw new Error("ContexteCaptureEcran absent : composer l'application avec ses fournisseurs.");
  return capture;
}
