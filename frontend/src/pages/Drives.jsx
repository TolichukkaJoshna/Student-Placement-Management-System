import { useEffect, useState } from "react";
import { companiesApi, drivesApi, errorMessage } from "../api.js";
import { BRANCHES, DRIVE_STATUSES } from "../constants.js";
import Modal from "../components/Modal.jsx";
import StatusBadge from "../components/StatusBadge.jsx";

const empty = {
  companyId: "",
  jobRole: "",
  minCgpa: 7,
  eligibleBranches: ["CSE"],
  driveDate: "",
  status: "UPCOMING",
  packageLpa: 8,
  jobLocation: "",
};

export default function Drives() {
  const [rows, setRows] = useState([]);
  const [companies, setCompanies] = useState([]);
  const [q, setQ] = useState("");
  const [status, setStatus] = useState("");
  const [form, setForm] = useState(empty);
  const [editingId, setEditingId] = useState(null);
  const [open, setOpen] = useState(false);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");

  async function load() {
    try {
      setError("");
      const [drives, companyRows] = await Promise.all([
        drivesApi.list({ q, status: status || undefined }),
        companiesApi.list({}),
      ]);
      setRows(drives);
      setCompanies(companyRows);
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  useEffect(() => { load(); }, []);

  function onChange(e) {
    const { name, value } = e.target;
    setForm((prev) => ({
      ...prev,
      [name]: ["minCgpa", "packageLpa", "companyId"].includes(name) ? Number(value) : value,
    }));
  }

  function toggleBranch(branch) {
    setForm((prev) => {
      const has = prev.eligibleBranches.includes(branch);
      return {
        ...prev,
        eligibleBranches: has
          ? prev.eligibleBranches.filter((b) => b !== branch)
          : [...prev.eligibleBranches, branch],
      };
    });
  }

  async function save(e) {
    e.preventDefault();
    try {
      const payload = { ...form, companyId: Number(form.companyId) };
      if (editingId) await drivesApi.update(editingId, payload);
      else await drivesApi.create(payload);
      setOpen(false);
      setNotice(editingId ? "Drive updated." : "Drive created.");
      await load();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  async function remove(id) {
    if (!window.confirm("Delete this drive and its applications?")) return;
    try {
      await drivesApi.remove(id);
      setNotice("Drive deleted.");
      await load();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  return (
    <>
      <div className="page-head">
        <div>
          <h2>Placement drives</h2>
          <p className="lede">Job role, CGPA cutoff, eligible branches, date, and status.</p>
        </div>
        <button className="btn btn-gold" type="button" onClick={() => { setEditingId(null); setForm({ ...empty, companyId: companies[0]?.id || "" }); setOpen(true); }}>
          Add drive
        </button>
      </div>
      {error && <div className="banner error">{error}</div>}
      {notice && <div className="banner ok">{notice}</div>}
      <div className="toolbar">
        <input placeholder="Search role or company" value={q} onChange={(e) => setQ(e.target.value)} />
        <select value={status} onChange={(e) => setStatus(e.target.value)}>
          <option value="">All statuses</option>
          {DRIVE_STATUSES.map((s) => <option key={s}>{s}</option>)}
        </select>
        <button className="btn btn-primary" type="button" onClick={load}>Search</button>
        <button className="btn btn-ghost" type="button" onClick={() => { setQ(""); setStatus(""); load(); }}>Reset</button>
      </div>
      <div className="card table-wrap">
        <table>
          <thead>
            <tr>
              <th>Company</th><th>Role</th><th>Min CGPA</th><th>Branches</th><th>Date</th><th>Status</th><th></th>
            </tr>
          </thead>
          <tbody>
            {rows.map((d) => (
              <tr key={d.id}>
                <td>{d.companyName}</td>
                <td>{d.jobRole}</td>
                <td>{d.minCgpa}</td>
                <td>{(d.eligibleBranches || []).join(", ")}</td>
                <td>{d.driveDate}</td>
                <td><StatusBadge value={d.status} /></td>
                <td className="btn-row">
                  <button className="btn btn-ghost" type="button" onClick={() => {
                    setEditingId(d.id);
                    setForm({
                      companyId: d.companyId,
                      jobRole: d.jobRole,
                      minCgpa: d.minCgpa,
                      eligibleBranches: d.eligibleBranches || [],
                      driveDate: d.driveDate,
                      status: d.status,
                      packageLpa: d.packageLpa || 0,
                      jobLocation: d.jobLocation || "",
                    });
                    setOpen(true);
                  }}>Edit</button>
                  <button className="btn btn-danger" type="button" onClick={() => remove(d.id)}>Delete</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {!rows.length && <p className="empty">No drives match the current filters.</p>}
      </div>
      {open && (
        <Modal title={editingId ? "Edit drive" : "Add drive"} onClose={() => setOpen(false)}>
          <form className="form-grid" onSubmit={save}>
            <label>Company
              <select name="companyId" value={form.companyId} onChange={onChange} required>
                <option value="">Select company</option>
                {companies.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
              </select>
            </label>
            <label>Job role<input name="jobRole" value={form.jobRole} onChange={onChange} required /></label>
            <label>Minimum CGPA<input name="minCgpa" type="number" min="0" max="10" step="0.1" value={form.minCgpa} onChange={onChange} required /></label>
            <label>Date<input name="driveDate" type="date" value={form.driveDate} onChange={onChange} required /></label>
            <label>Status
              <select name="status" value={form.status} onChange={onChange}>
                {DRIVE_STATUSES.map((s) => <option key={s}>{s}</option>)}
              </select>
            </label>
            <label>Package (LPA)<input name="packageLpa" type="number" min="0" step="0.1" value={form.packageLpa} onChange={onChange} /></label>
            <label className="span-2">Job location<input name="jobLocation" value={form.jobLocation} onChange={onChange} /></label>
            <div className="span-2">
              <strong>Eligible branches</strong>
              <div className="checks">
                {BRANCHES.map((b) => (
                  <label key={b}>
                    <input type="checkbox" checked={form.eligibleBranches.includes(b)} onChange={() => toggleBranch(b)} />
                    {b}
                  </label>
                ))}
              </div>
            </div>
            <div className="span-2"><button className="btn btn-primary" type="submit">Save</button></div>
          </form>
        </Modal>
      )}
    </>
  );
}
