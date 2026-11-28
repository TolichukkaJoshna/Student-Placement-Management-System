import { useEffect, useState } from "react";
import { errorMessage, studentsApi } from "../api.js";
import { BRANCHES } from "../constants.js";
import Modal from "../components/Modal.jsx";

const empty = {
  fullName: "",
  email: "",
  rollNumber: "",
  branch: "CSE",
  cgpa: 8,
  phone: "",
  graduationYear: 2026,
};

export default function Students() {
  const [rows, setRows] = useState([]);
  const [q, setQ] = useState("");
  const [branch, setBranch] = useState("");
  const [form, setForm] = useState(empty);
  const [editingId, setEditingId] = useState(null);
  const [open, setOpen] = useState(false);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");

  async function load() {
    try {
      setError("");
      setRows(await studentsApi.list({ q, branch }));
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  useEffect(() => { load(); }, []);

  function onChange(e) {
    const { name, value } = e.target;
    setForm((prev) => ({ ...prev, [name]: name === "cgpa" || name === "graduationYear" ? Number(value) : value }));
  }

  async function save(e) {
    e.preventDefault();
    try {
      if (editingId) await studentsApi.update(editingId, form);
      else await studentsApi.create(form);
      setOpen(false);
      setNotice(editingId ? "Student updated." : "Student added.");
      await load();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  async function remove(id) {
    if (!window.confirm("Delete this student and their applications?")) return;
    try {
      await studentsApi.remove(id);
      setNotice("Student deleted.");
      await load();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  return (
    <>
      <div className="page-head">
        <div>
          <h2>Students</h2>
          <p className="lede">Search by name, email, or roll number. Filter by branch.</p>
        </div>
        <button className="btn btn-gold" type="button" onClick={() => { setEditingId(null); setForm(empty); setOpen(true); }}>
          Add student
        </button>
      </div>
      {error && <div className="banner error">{error}</div>}
      {notice && <div className="banner ok">{notice}</div>}
      <div className="toolbar">
        <input placeholder="Search students" value={q} onChange={(e) => setQ(e.target.value)} />
        <select value={branch} onChange={(e) => setBranch(e.target.value)}>
          <option value="">All branches</option>
          {BRANCHES.map((b) => <option key={b}>{b}</option>)}
        </select>
        <button className="btn btn-primary" type="button" onClick={load}>Search</button>
        <button className="btn btn-ghost" type="button" onClick={() => { setQ(""); setBranch(""); studentsApi.list({}).then(setRows); }}>Reset</button>
      </div>
      <div className="card table-wrap">
        <table>
          <thead>
            <tr>
              <th>Name</th><th>Roll</th><th>Branch</th><th>CGPA</th><th>Email</th><th>Year</th><th></th>
            </tr>
          </thead>
          <tbody>
            {rows.map((s) => (
              <tr key={s.id}>
                <td>{s.fullName}</td>
                <td>{s.rollNumber}</td>
                <td>{s.branch}</td>
                <td>{s.cgpa}</td>
                <td>{s.email}</td>
                <td>{s.graduationYear}</td>
                <td className="btn-row">
                  <button className="btn btn-ghost" type="button" onClick={() => { setEditingId(s.id); setForm(s); setOpen(true); }}>Edit</button>
                  <button className="btn btn-danger" type="button" onClick={() => remove(s.id)}>Delete</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {!rows.length && <p className="empty">No students match the current filters.</p>}
      </div>
      {open && (
        <Modal title={editingId ? "Edit student" : "Add student"} onClose={() => setOpen(false)}>
          <form className="form-grid" onSubmit={save}>
            <label>Full name<input name="fullName" value={form.fullName} onChange={onChange} required /></label>
            <label>Email<input name="email" type="email" value={form.email} onChange={onChange} required /></label>
            <label>Roll number<input name="rollNumber" value={form.rollNumber} onChange={onChange} required /></label>
            <label>Branch
              <select name="branch" value={form.branch} onChange={onChange}>
                {BRANCHES.map((b) => <option key={b}>{b}</option>)}
              </select>
            </label>
            <label>CGPA<input name="cgpa" type="number" min="0" max="10" step="0.01" value={form.cgpa} onChange={onChange} required /></label>
            <label>Graduation year<input name="graduationYear" type="number" min="2000" max="2100" value={form.graduationYear} onChange={onChange} required /></label>
            <label className="span-2">Phone<input name="phone" value={form.phone || ""} onChange={onChange} /></label>
            <div className="span-2 btn-row">
              <button className="btn btn-primary" type="submit">Save</button>
            </div>
          </form>
        </Modal>
      )}
    </>
  );
}
