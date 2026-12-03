import React, { createContext, useCallback, useContext, useEffect, useState } from "react";

const DEFAULTS = {
  theme: "light",      // light | dark | contrast-yellow | contrast-navy
  fontScale: 100,      // 100 - 200 (%)
  lineSpacing: 1.6,    // 1.4 - 2.4
  focusMode: false,    // single column, large buttons, no animation
  patterns: true,      // colour-blind safe: status shown with icon + text + pattern
};

const PrefsContext = createContext(null);
export const usePrefs = () => useContext(PrefsContext);

function load() {
  try {
    return { ...DEFAULTS, ...JSON.parse(localStorage.getItem("vp_prefs") || "{}") };
  } catch {
    return DEFAULTS;
  }
}

export function PrefsProvider({ children }) {
  const [prefs, setPrefs] = useState(load);
  const [message, setMessage] = useState("");

  useEffect(() => {
    const root = document.documentElement;
    root.dataset.theme = prefs.theme;
    root.dataset.focus = prefs.focusMode ? "on" : "off";
    root.dataset.patterns = prefs.patterns ? "on" : "off";
    root.style.fontSize = `${prefs.fontScale}%`;
    root.style.setProperty("--line-spacing", String(prefs.lineSpacing));
    try { localStorage.setItem("vp_prefs", JSON.stringify(prefs)); } catch { /* ignore */ }
  }, [prefs]);

  const update = useCallback((patch) => setPrefs((p) => ({ ...p, ...patch })), []);
  const reset = useCallback(() => setPrefs(DEFAULTS), []);
  const announce = useCallback((text) => {
    setMessage("");
    setTimeout(() => setMessage(text), 30); // re-trigger the live region
  }, []);

  return (
    <PrefsContext.Provider value={{ prefs, update, reset, announce }}>
      {children}
      <div className="sr-only" role="status" aria-live="polite" aria-atomic="true">{message}</div>
    </PrefsContext.Provider>
  );
}
