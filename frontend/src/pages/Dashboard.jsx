import { useEffect, useState } from "react";
import { dashboardApi, errorMessage } from "../api.js";

function Bars({ data }) {
  const entries = Object.entries(data || {});
  const max = Math.max(1, ...entries.map(([, n]) => Number(n)));
  if (!entries.length) return <p className="empty">No data yet.</p>;
  return entries.map(([label, value]) => (
    <div className="bar-row" key={label}>
      <span>{label}</span>
      <div className="bar"><span style={{ width: `${(Number(value) / max) * 100}%` }} /></div>
      <strong>{value}</strong>
    </div>
  ));
}

export default function Dashboard() {
  const [stats, setStats] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    dashboardApi.stats()
      .then(setStats)
      .catch((err) => setError(errorMessage(err)));
  }, []);

  if (error) return <div className="banner error">{error}. Start the Spring Boot API on port 8080 and confirm MySQL credentials.</div>;
  if (!stats) return <p className="empty">Loading placement statistics…</p>;

  return (
    <>
      <div className="page-head">
        <div>
          <h2>Placement overview</h2>
          <p className="lede">Live counts from `placement_db`. Add students, companies, and drives to populate the office.</p>
        </div>
      </div>
      <div className="stats-grid">
        <article className="card stat-card"><div className="label">Students</div><div className="value">{stats.totalStudents}</div></article>
        <article className="card stat-card"><div className="label">Companies</div><div className="value">{stats.totalCompanies}</div></article>
        <article className="card stat-card"><div className="label">Drives</div><div className="value">{stats.totalDrives}</div></article>
        <article className="card stat-card">
          <div className="label">Placement rate</div>
          <div className="value">{stats.placementRate}%</div>
          <p className="lede">{stats.selectedCount} unique selected students</p>
        </article>
      </div>
      <div className="split" style={{ marginTop: "1rem" }}>
        <section className="card">
          <h3>Applications by status</h3>
          <Bars data={stats.applicationsByStatus} />
        </section>
        <section className="card">
          <h3>Drives by status</h3>
          <Bars data={stats.drivesByStatus} />
        </section>
      </div>
      <section className="card" style={{ marginTop: "1rem" }}>
        <h3>Students by branch</h3>
        <Bars data={stats.studentsByBranch} />
      </section>
    </>
  );
}
