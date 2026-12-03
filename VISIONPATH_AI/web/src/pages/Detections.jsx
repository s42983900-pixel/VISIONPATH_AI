import React from "react";
import { useFetch } from "../hooks";
import { DataTable, Loading, ErrorNote, StatCard } from "../components/Common.jsx";

export default function Detections() {
  const stats = useFetch("/detections/stats");
  const recent = useFetch("/detections/recent");
  const max = Math.max(1, ...(stats.data?.by_label || []).map((l) => l.count));

  return (
    <section aria-labelledby="h">
      <h1 id="h" tabIndex={-1}>AI detection statistics</h1>
      {stats.loading && <Loading what="statistics" />}
      {stats.error && <ErrorNote error={stats.error} onRetry={stats.reload} />}
      {stats.data && (
        <>
          <div className="stats" role="group" aria-label="Detection totals">
            <StatCard label="Total detections" value={stats.data.total} />
            <StatCard label="High-risk detections" value={stats.data.high_risk} />
          </div>
          <h2>Most detected objects</h2>
          {stats.data.by_label.length === 0 ? <p className="muted">No detections logged yet.</p> : (
            <ul className="bars">
              {stats.data.by_label.map((l) => (
                <li key={l.label}>
                  <span className="bar-label">{l.label}: {l.count}</span>
                  <meter min="0" max={max} value={l.count} aria-label={`${l.label} detected ${l.count} times`}>{l.count}</meter>
                </li>
              ))}
            </ul>
          )}
        </>
      )}
      <h2>Recent detections</h2>
      {recent.error && <ErrorNote error={recent.error} onRetry={recent.reload} />}
      {recent.data && (
        <DataTable caption="Latest detection events" rows={recent.data.events}
          columns={[
            { key: "user_name", label: "User" }, { key: "label", label: "Object" },
            { key: "distance_m", label: "Distance (m)" }, { key: "side", label: "Direction" },
            { key: "risk", label: "Risk" }, { key: "created_at", label: "Time" },
          ]} />
      )}
    </section>
  );
}
