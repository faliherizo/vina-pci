import "@testing-library/jest-dom/vitest";
import { cleanup } from "@testing-library/react";
import { afterEach } from "vitest";

/** jsdom n'implémente pas `showModal()` : comportement minimal du `<dialog>` modal natif. */
function installerDialogue(): void {
  const prototype = HTMLDialogElement.prototype as Partial<HTMLDialogElement> & HTMLElement;
  prototype.showModal = function showModal(this: HTMLDialogElement) {
    this.setAttribute("open", "");
  };
  prototype.close = function close(this: HTMLDialogElement) {
    if (!this.hasAttribute("open")) return;
    this.removeAttribute("open");
    this.dispatchEvent(new Event("close"));
  };
}

installerDialogue();

afterEach(() => {
  cleanup();
});
