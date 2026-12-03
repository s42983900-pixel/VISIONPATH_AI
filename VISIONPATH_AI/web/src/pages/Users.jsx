import React from "react";
import { api } from "../api";
import { useFetch } from "../hooks";
import { usePrefs } from "../prefs.jsx";
import { DataTable, Loading, ErrorNote, StatusBadge } from "../components/Common.jsx";

export default function Users() {
  const { data, error, loading, reload } = useFetch("/users");
  const { announce } = usePrefs();

  async function remove(u) {
    if (!window.confirm(`Delete ${u.name} and all of their records?`)) return;
    await api(`/users/${u.id}`, { method: "DELETE" });
    announce(`${u.name} deleted`);
    reload();
  }
  async function toggleRole(u) {
    await api(`/users/${u.id}`, { method: "PATCH", body: { role: u.role === "admin" ? "user" : "admin" } });
    announce(`${u.name} role updated`);
    reload();
  }

  const columns = [
    { key: "name", label: "Name" },
    { key: "email", label: "Email" },
    { key: "role", label: "Role", render: (u) => <StatusBadge status={u.role} /> },
    { key: "last_login", label: "Last login" },
    { key: "actions", label: "Actions", render: (u) => (
      <>
        <button onClick={() => toggleRole(u)} aria-label={`Change role of ${u.name}`}>Toggle role</button>{" "}
        <button onClick={() => remove(u)} aria-label={`Delete ${u.name}`}>Delete</button>
      </>) },
  ];

  return (
    <section aria-labelledby="h">
      <h1 id="h" tabIndex={-1}>User management</h1>
      {loading && <Loading what="users" />}
      {error && <ErrorNote error={error} onRetry={reload} />}
      {data && <DataTable caption="Registered users" columns={columns} rows={data.users} />}
    </section>
  );
}
