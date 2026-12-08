import { act, renderHook } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { SANS_FILTRE, useListePaginee } from "./useListePaginee";

const A = Array.from({ length: 25 }, (_, rang) => ({ rang }));
const B = Array.from({ length: 25 }, (_, rang) => ({ rang: rang + 100 }));

describe("useListePaginee (ST-59)", () => {
  it("revient à la première page quand les éléments de la liste changent", () => {
    // Arrange
    const rendu = renderHook(({ elements }) => useListePaginee(elements, SANS_FILTRE), { initialProps: { elements: A } });
    act(() => { rendu.result.current.changerPage(3); });

    // Act
    rendu.rerender({ elements: B });

    // Assert
    expect(rendu.result.current.page).toBe(1);
    expect(rendu.result.current.visibles[0]).toBe(B[0]);
  });

  it("garde la page courante pour une nouvelle liste aux mêmes éléments", () => {
    // Arrange
    const rendu = renderHook(({ elements }) => useListePaginee(elements, SANS_FILTRE), { initialProps: { elements: A } });
    act(() => { rendu.result.current.changerPage(3); });

    // Act
    rendu.rerender({ elements: [...A] });

    // Assert
    expect(rendu.result.current.page).toBe(3);
  });

  it("revient à la première page quand la liste raccourcit", () => {
    // Arrange
    const rendu = renderHook(({ elements }) => useListePaginee(elements, SANS_FILTRE), { initialProps: { elements: A } });
    act(() => { rendu.result.current.changerPage(2); });

    // Act
    rendu.rerender({ elements: A.slice(0, 15) });

    // Assert
    expect(rendu.result.current.page).toBe(1);
  });
});
