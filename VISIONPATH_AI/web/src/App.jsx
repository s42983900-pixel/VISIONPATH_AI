import React, { useEffect, useState } from "react";
import { api, getToken, setToken } from "./api";
import { useHashRoute } from "./hooks";
import SettingsPanel from "./components/SettingsPanel.jsx";
import Login from "./pages/Login.jsx";
import Dashboard from "./pages/Dashboard.jsx";
import Users from "./pages/Users.jsx";
import Activity from "./pages/Activity.jsx";
import Locations from "./pages/Locations.jsx";
import Detections from "./pages/Detections.jsx";
import Emergency from "./pages/Emergency.jsx";
import Status from "./pages/Status.jsx";
import VoiceCommands from "./components/VoiceCommands.jsx";

const PAGES = {
  dashboard: ["Dashboard", Dashboard],
  users: ["Users", Users],
  activity: ["Activity", Activity],
  locations: ["Locations", Locations],
  detections: ["AI detections", Detections],
  emergency: ["Emergency", Emergency],
  status: ["System status", Status],
};

export default function App() {
  const route = useHashRoute();
  const [user, setUser] = useState(null);
  const [checking, setChecking] = useState(Boolean(getToken()));

  useEffect(() => {
    if (!getToken()) return;
    api("/auth/me")
      .then((d) => setUser(d.user.role === "admin" ? d.user : null))
      .catch(() => setToken(null))
      .finally(() => setChecking(false));
  }, []);

  // Move focus to the page heading on navigation so screen-reader users hear where they are.
  useEffect(() => {
    const h = document.querySelector("main h1");
    if (h) h.focus();
    const label = PAGES[route]?.[0];
    document.title = `${label || "Sign in"} - VisionPath AI`;
  }, [route, user, checking]);

  const [label, Page] = PAGES[route] || PAGES.dashboard;

  function logout() {
    setToken(null);
    setUser(null);
    window.location.hash = "#/dashboard";
  }

  return (
    <>
      <a className="skip" href="#main">Skip to main content</a>
      <header>
        <p className="brand">VisionPath AI <span className="muted">Admin</span></p>
        <SettingsPanel />
        {user && <button onClick={logout}>Sign out</button>}
      </header>
      {user && (
        <nav aria-label="Main">
          <ul>
            {Object.entries(PAGES).map(([key, [text]]) => (
              <li key={key}>
                <a href={`#/${key}`} aria-current={route === key ? "page" : undefined}>{text}</a>
              </li>
            ))}
          </ul>
        </nav>
      )}
      {user && <VoiceCommands />}
      
      <main id="main">
        {checking ? <p role="status">Checking your session…</p>
          : user ? <Page key={label} /> : <Login onLogin={setUser} />}
      </main>
      <footer>
        <p>Educational prototype. Not a substitute for a white cane or guide dog.</p>
      </footer>
    </>
  );
}
