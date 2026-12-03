import React from "react";
import { useFetch } from "../hooks";
import { Loading, ErrorNote, StatusBadge } from "../components/Common.jsx";

export default function Status() {
  const { data, error, loading, reload } = useFetch("/status");
  return (
    <section aria-labelledby="h">
      <h1 id="h" tabIndex={-1}>System status</h1>
      {loading && <Loading what="status" />}
      {error && <ErrorNote error={error} onRetry={reload} />}
      {data && (
        <dl className="status-list">
          <dt>API server</dt><dd><StatusBadge status={data.status} /></dd>
          <dt>Database</dt><dd><StatusBadge status={data.database} /></dd>
          <dt>Server time (UTC)</dt><dd>{data.time}</dd>
        </dl>
      )}
      <button onClick={reload}>Refresh status</button>
    </section>
  );
}
