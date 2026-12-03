import React, { useEffect, useRef, useState } from "react";
import { usePrefs } from "../prefs.jsx";

const THEMES = [
  ["light", "Light"],
  ["dark", "Dark"],
  ["contrast-yellow", "High contrast: yellow on black"],
  ["contrast-navy", "High contrast: white on navy"],
];

/** Accessibility settings: theme, text size, line spacing, focus mode, patterns. */
export default function SettingsPanel() {
  const { prefs, update, reset, announce } = usePrefs();
  const [open, setOpen] = useState(false);
  const btn = useRef(null);
  const panel = useRef(null);

  useEffect(() => {
    if (!open) return;
    panel.current?.querySelector("input,select,button")?.focus();
    const onKey = (e) => {
      if (e.key === "Escape") { setOpen(false); btn.current?.focus(); }
    };
    document.addEventListener("keydown", onKey);
    return () => document.removeEventListener("keydown", onKey);
  }, [open]);

  return (
    <div className="settings">
      <button ref={btn} aria-expanded={open} aria-controls="a11y-panel" onClick={() => setOpen(!open)}>
        Accessibility settings
      </button>
      {open && (
        <section id="a11y-panel" ref={panel} className="panel" aria-label="Accessibility settings">
          <fieldset>
            <legend>Colour theme</legend>
            {THEMES.map(([value, label]) => (
              <label key={value} className="row">
                <input type="radio" name="theme" value={value} checked={prefs.theme === value}
                  onChange={() => { update({ theme: value }); announce(`${label} theme applied`); }} />
                {label}
              </label>
            ))}
          </fieldset>

          <label className="field">
            Text size: {prefs.fontScale}%
            <input type="range" min="100" max="200" step="10" value={prefs.fontScale}
              onChange={(e) => update({ fontScale: Number(e.target.value) })} />
          </label>

          <label className="field">
            Line spacing: {prefs.lineSpacing}
            <input type="range" min="1.4" max="2.4" step="0.2" value={prefs.lineSpacing}
              onChange={(e) => update({ lineSpacing: Number(e.target.value) })} />
          </label>

          <label className="row">
            <input type="checkbox" checked={prefs.focusMode}
              onChange={(e) => { update({ focusMode: e.target.checked }); announce(e.target.checked ? "Focus mode on" : "Focus mode off"); }} />
            Focus mode (single column, large buttons, no animation)
          </label>

          <label className="row">
            <input type="checkbox" checked={prefs.patterns}
              onChange={(e) => update({ patterns: e.target.checked })} />
            Colour-blind safe patterns on status labels
          </label>

          <div className="row">
            <button onClick={() => { reset(); announce("Settings reset"); }}>Reset to defaults</button>
            <button onClick={() => { setOpen(false); btn.current?.focus(); }}>Close (Esc)</button>
          </div>
        </section>
      )}
    </div>
  );
}
