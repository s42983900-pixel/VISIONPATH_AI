import React from "react";
import { useFetch } from "../hooks";
import { DataTable, Loading, ErrorNote, StatusBadge } from "../components/Common.jsx";

export default function Activity() {
  const { data, error, loading, reload } = useFetch("/activity/sessions");
  const columns = [
    { key: "user_name", label: "User" },
    { key: "mode", label: "Mode" },
    { key: "destination", label: "Destination" },
    { key: "status", label: "Status", render: (s) => <StatusBadge status={s.status} /> },
    { key: "distance_m", label: "Distance (m)" },
    { key: "started_at", label: "Started" },
    { key: "ended_at", label: "Ended" },
  ];
  return (
    <section aria-labelledby="h">
      <h1 id="h" tabIndex={-1}>Navigation activity</h1>
      <p className="muted">Records of navigation and scanning sessions started from the mobile app. This page is read-only: the dashboard never controls a user's movement.</p>
      {loading && <Loading what="activity" />}
      {error && <ErrorNote error={error} onRetry={reload} />}
      {data && <DataTable caption="Navigation sessions, newest first" columns={columns} rows={data.sessions} />}
    </section>
  );
}
