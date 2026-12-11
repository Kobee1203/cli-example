import { describe, expect, it } from "vitest";
import { hslToRgb, renderPalette, xterm256Rgb } from "../src/colors/palette.js";
import { stripAnsi } from "../src/utils/ansi.js";

describe("color palette", () => {
  it("maps xterm 256-color indexes to RGB", () => {
    expect(xterm256Rgb(1)).toEqual([205, 0, 0]);
    expect(xterm256Rgb(16)).toEqual([0, 0, 0]);
    expect(xterm256Rgb(196)).toEqual([255, 0, 0]);
    expect(xterm256Rgb(231)).toEqual([255, 255, 255]);
    expect(xterm256Rgb(232)).toEqual([8, 8, 8]);
    expect(xterm256Rgb(255)).toEqual([238, 238, 238]);
  });

  it("converts HSL to RGB", () => {
    expect(hslToRgb(0, 1, 0.5)).toEqual([255, 0, 0]);
    expect(hslToRgb(120, 1, 0.5)).toEqual([0, 255, 0]);
    expect(hslToRgb(240, 1, 0.5)).toEqual([0, 0, 255]);
  });

  it("labels the cells of the 256-color tier with their index", () => {
    const text = stripAnsi(renderPalette("256", true).join("\n"));
    for (const index of [0, 15, 16, 196, 231, 232, 255]) {
      expect(text).toMatch(new RegExp(`(^|\\s)${index}(\\s|$)`, "m"));
    }
  });

  it("emits no ANSI codes when colors are disabled", () => {
    for (const tier of ["16", "256", "truecolor"] as const) {
      const text = renderPalette(tier, false).join("\n");
      expect(text).toBe(stripAnsi(text));
    }
  });

  it("uses background color codes for each tier", () => {
    expect(renderPalette("16", true).join("\n")).toContain("\x1b[101m");
    expect(renderPalette("256", true).join("\n")).toContain("\x1b[48;5;196;");
    expect(renderPalette("truecolor", true).join("\n")).toContain("\x1b[48;2;");
  });
});
