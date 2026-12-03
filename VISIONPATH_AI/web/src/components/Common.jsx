import React from "react";

/** Status shown with icon + text + pattern, never colour alone. */
export function StatusBadge({ status }) {
  const map = {
    ok: ["✔", "Working", "ok"], up: ["✔", "Online", "ok"],
    degraded: ["!", "Degraded", "warn"], down: ["✖", "Offline", "bad"],
    open: ["▲", "Open", "bad"], resolved: ["✔", "Resolved", "ok"],
    active: ["●", "Active", "warn"], completed: ["✔", "Completed", "ok"], aborted: ["✖", "Aborted", "bad"],
    admin: ["★", "Admin", "warn"], user: ["•", "User", "ok"],
  };
  const [icon, text, kind] = map[status] || ["?", String(status), "warn"];
  return (
    <span className={`badge badge-${kind}`}>
      <span aria-hidden="true">{icon}</span> {text}
    </span>
  );
}

/** Accessible table: caption, header scopes, stacks into cards on narrow screens/zoom. */
export function DataTable({ caption, columns, rows, empty = "No records yet." }) {
  if (!rows || rows.length === 0) return <p className="muted">{empty}</p>;
  return (
    <table className="data">
      <caption>{caption}</caption>
      <thead>
        <tr>{columns.map((c) => <th key={c.key} scope="col">{c.label}</th>)}</tr>
      </thead>
      <tbody>
        {rows.map((r, i) => (
          <tr key={r.id ?? i}>
            {columns.map((c) => (
              <td key={c.key} data-label={c.label}>{c.render ? c.render(r) : r[c.key] ?? "—"}</td>
            ))}
          </tr>
        ))}
      </tbody>
    </table>
  );
}

export function Loading({ what }) {
  return <p role="status">Loading {what}…</p>;
}

export function ErrorNote({ error, onRetry }) {
  return (
    <div role="alert" className="alert">
      <p><strong>Something went wrong:</strong> {error.message}</p>
      {onRetry && <button onClick={onRetry}>Try again</button>}
    </div>
  );
}

export function StatCard({ label, value }) {
  return (
    <div className="stat">
      <span className="stat-value">{value ?? "—"}</span>
      <span className="stat-label">{label}</span>
    </div>
  );
}
