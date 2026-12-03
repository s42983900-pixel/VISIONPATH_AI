import React from "react";
import { useFetch } from "../hooks";
import { Loading, ErrorNote, StatCard, StatusBadge } from "../components/Common.jsx";

export default function Dashboard() {
  const summary = useFetch("/status/summary");
  const health = useFetch("/status");
  return (
    <section aria-labelledby="h">
      <h1 id="h" tabIndex={-1}>Dashboard overview</h1>
      <p className="notice">
        VisionPath AI is a navigation <em>aid</em>. It must never replace a white cane or guide dog,
        especially near roads or stairs.
      </p>
      {summary.loading && <Loading what="summary" />}
      {summary.error && <ErrorNote error={summary.error} onRetry={summary.reload} />}
      {summary.data && (
        <div className="stats" role="group" aria-label="System totals">
          <StatCard label="Registered users" value={summary.data.users} />
          <StatCard label="Saved locations" value={summary.data.locations} />
          <StatCard label="Navigation sessions" value={summary.data.sessions} />
          <StatCard label="Active sessions" value={summary.data.active_sessions} />
          <StatCard label="AI detections" value={summary.data.detections} />
          <StatCard label="Open emergency alerts" value={summary.data.open_alerts} />
        </div>
      )}
      <h2>Server status</h2>
      {health.data && <p><StatusBadge status={health.data.status} /> Database: <StatusBadge status={health.data.database} /></p>}
    </section>
  );
}
