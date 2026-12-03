import React, { useState } from "react";
import { api } from "../api";
import { useFetch } from "../hooks";
import { usePrefs } from "../prefs.jsx";
import { DataTable, Loading, ErrorNote } from "../components/Common.jsx";

const SAMPLE_MAP = JSON.stringify({
  nodes: [{ id: "entrance", x: 0, y: 0 }, { id: "corridor", x: 5, y: 0 }, { id: "room101", x: 5, y: 4 }],
  edges: [["entrance", "corridor"], ["corridor", "room101"]],
}, null, 2);

export default function Locations() {
  const { data, error, loading, reload } = useFetch("/locations");
  const { announce } = usePrefs();
  const [form, setForm] = useState({ name: "", type: "outdoor", description: "", latitude: "", longitude: "", map: "" });
  const [formError, setFormError] = useState("");
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  async function submit(e) {
    e.preventDefault();
    setFormError("");
    try {
      const body = {
        name: form.name, type: form.type, description: form.description,
        latitude: form.latitude ? Number(form.latitude) : null,
        longitude: form.longitude ? Number(form.longitude) : null,
      };
      if (form.type === "indoor") body.map = form.map || SAMPLE_MAP;
      await api("/locations", { method: "POST", body });
      announce(`${form.name} saved`);
      setForm({ name: "", type: "outdoor", description: "", latitude: "", longitude: "", map: "" });
      reload();
    } catch (err) {
      setFormError(err.message);
    }
  }
  async function remove(l) {
    if (!window.confirm(`Delete location ${l.name}?`)) return;
    await api(`/locations/${l.id}`, { method: "DELETE" });
    announce(`${l.name} deleted`);
    reload();
  }

  const columns = [
    { key: "name", label: "Name" },
    { key: "type", label: "Type" },
    { key: "description", label: "Description" },
    { key: "coords", label: "Coordinates", render: (l) => (l.latitude != null ? `${l.latitude}, ${l.longitude}` : "—") },
    { key: "indoor", label: "Indoor map", render: (l) => (l.map ? `${l.map.nodes.length} points` : "—") },
    { key: "actions", label: "Actions", render: (l) => <button onClick={() => remove(l)} aria-label={`Delete ${l.name}`}>Delete</button> },
  ];

  return (
    <section aria-labelledby="h">
      <h1 id="h" tabIndex={-1}>Locations and indoor maps</h1>
      {loading && <Loading what="locations" />}
      {error && <ErrorNote error={error} onRetry={reload} />}
      {data && <DataTable caption="Saved locations" columns={columns} rows={data.locations} />}

      <h2>Add a location</h2>
      <form className="form" onSubmit={submit}>
        <label>Name <input value={form.name} onChange={set("name")} required /></label>
        <label>Type
          <select value={form.type} onChange={set("type")}>
            <option value="outdoor">Outdoor (GPS)</option>
            <option value="indoor">Indoor (mapped rooms and corridors)</option>
          </select>
        </label>
        <label>Description <input value={form.description} onChange={set("description")} /></label>
        <label>Latitude <input type="number" step="any" value={form.latitude} onChange={set("latitude")} /></label>
        <label>Longitude <input type="number" step="any" value={form.longitude} onChange={set("longitude")} /></label>
        {form.type === "indoor" && (
          <label>Indoor map (JSON with nodes and edges; leave empty to use a sample)
            <textarea rows="8" value={form.map} onChange={set("map")} placeholder={SAMPLE_MAP} />
          </label>
        )}
        {formError && <p role="alert" className="alert">{formError}</p>}
        <button type="submit">Save location</button>
      </form>
    </section>
  );
}
