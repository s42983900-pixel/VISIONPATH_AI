import React from "react";
import { api } from "../api";
import { useFetch } from "../hooks";
import { usePrefs } from "../prefs.jsx";
import { DataTable, Loading, ErrorNote, StatusBadge } from "../components/Common.jsx";

export default function Emergency() {
  const { data, error, loading, reload } = useFetch("/emergency/alerts");
  const { announce } = usePrefs();

  async function resolve(a) {
    await api(`/emergency/alerts/${a.id}`, { method: "PATCH", body: { status: "resolved" } });
    announce("Alert marked as resolved");
    reload();
  }

  const columns = [
    { key: "user_name", label: "User" },
    { key: "message", label: "Message" },
    { key: "location", label: "Location", render: (a) => (a.latitude != null ? `${a.latitude}, ${a.longitude}` : "Unknown") },
    { key: "status", label: "Status", render: (a) => <StatusBadge status={a.status} /> },
    { key: "created_at", label: "Time" },
    { key: "actions", label: "Actions", render: (a) => a.status === "open"
        ? <button onClick={() => resolve(a)} aria-label={`Resolve alert from ${a.user_name}`}>Mark resolved</button> : "—" },
  ];
  return (
    <section aria-labelledby="h">
      <h1 id="h" tabIndex={-1}>Emergency notification records</h1>
      <p className="muted">The phone notifies the user's emergency contacts by SMS. This page keeps a record so administrators can follow up.</p>
      {loading && <Loading what="alerts" />}
      {error && <ErrorNote error={error} onRetry={reload} />}
      {data && <DataTable caption="Emergency alerts, newest first" columns={columns} rows={data.alerts} />}
    </section>
  );
}
