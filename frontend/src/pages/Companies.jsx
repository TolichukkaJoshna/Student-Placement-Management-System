import { useEffect, useState } from "react";
import { companiesApi, errorMessage } from "../api.js";
import Modal from "../components/Modal.jsx";

const empty = { name: "", industry: "", location: "", website: "", contactEmail: "", description: "" };

export default function Companies() {
  const [rows, setRows] = useState([]);
  const [q, setQ] = useState("");
  const [form, setForm] = useState(empty);
  const [editingId, setEditingId] = useState(null);
  const [open, setOpen] = useState(false);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");

  async function load() {
    try {
      setError("");
      setRows(await companiesApi.list({ q }));
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  useEffect(() => { load(); }, []);

  function onChange(e) {
    setForm((prev) => ({ ...prev, [e.target.name]: e.target.value }));
  }

  async function save(e) {
    e.preventDefault();
    try {
      if (editingId) await companiesApi.update(editingId, form);
      else await companiesApi.create(form);
      setOpen(false);
      setNotice(editingId ? "Company updated." : "Company added.");
      await load();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  async function remove(id) {
    if (!window.confirm("Delete this company and its drives?")) return;
    try {
      await companiesApi.remove(id);
      setNotice("Company deleted.");
      await load();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  return (
    <>
      <div className="page-head">
        <div>
          <h2>Companies</h2>
          <p className="lede">Recruiting partners visiting campus.</p>
        </div>
        <button className="btn btn-gold" type="button" onClick={() => { setEditingId(null); setForm(empty); setOpen(true); }}>
          Add company
        </button>
      </div>
      {error && <div className="banner error">{error}</div>}
      {notice && <div className="banner ok">{notice}</div>}
      <div className="toolbar">
        <input placeholder="Search name, industry, or location" value={q} onChange={(e) => setQ(e.target.value)} />
        <button className="btn btn-primary" type="button" onClick={load}>Search</button>
        <button className="btn btn-ghost" type="button" onClick={() => { setQ(""); companiesApi.list({}).then(setRows); }}>Reset</button>
      </div>
      <div className="card table-wrap">
        <table>
          <thead>
            <tr><th>Name</th><th>Industry</th><th>Location</th><th>HR email</th><th></th></tr>
          </thead>
          <tbody>
            {rows.map((c) => (
              <tr key={c.id}>
                <td>{c.name}</td>
                <td>{c.industry}</td>
                <td>{c.location}</td>
                <td>{c.contactEmail}</td>
                <td className="btn-row">
                  <button className="btn btn-ghost" type="button" onClick={() => { setEditingId(c.id); setForm(c); setOpen(true); }}>Edit</button>
                  <button className="btn btn-danger" type="button" onClick={() => remove(c.id)}>Delete</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {!rows.length && <p className="empty">No companies yet.</p>}
      </div>
      {open && (
        <Modal title={editingId ? "Edit company" : "Add company"} onClose={() => setOpen(false)}>
          <form className="form-grid" onSubmit={save}>
            <label>Name<input name="name" value={form.name} onChange={onChange} required /></label>
            <label>Industry<input name="industry" value={form.industry} onChange={onChange} required /></label>
            <label>Location<input name="location" value={form.location} onChange={onChange} required /></label>
            <label>Website<input name="website" value={form.website || ""} onChange={onChange} /></label>
            <label className="span-2">HR email<input name="contactEmail" type="email" value={form.contactEmail} onChange={onChange} required /></label>
            <label className="span-2">Description<textarea name="description" value={form.description || ""} onChange={onChange} /></label>
            <div className="span-2"><button className="btn btn-primary" type="submit">Save</button></div>
          </form>
        </Modal>
      )}
    </>
  );
}
