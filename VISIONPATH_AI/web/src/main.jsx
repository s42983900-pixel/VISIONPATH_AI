import React from "react";
import { createRoot } from "react-dom/client";
import App from "./App.jsx";
import { PrefsProvider } from "./prefs.jsx";
import "./assets/accessibility.css";

createRoot(document.getElementById("root")).render(
  <React.StrictMode>
    <PrefsProvider>
      <App />
    </PrefsProvider>
  </React.StrictMode>
);
