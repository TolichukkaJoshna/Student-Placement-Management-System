import { useEffect, useState } from "react";
import { applicationsApi, drivesApi, errorMessage, studentsApi } from "../api.js";
import { APPLICATION_STATUSES } from "../constants.js";
import Modal from "../components/Modal.jsx";
import StatusBadge from "../components/StatusBadge.jsx";

export default function Applications() {
  const [rows, setRows] = useState([]);
  const [students, setStudents] = useState([]);
  const [drives, setDrives] = useState([]);
  const [status, setStatus] = useState("");
  const [studentId, setStudentId] = useState("");
  const [driveId, setDriveId] = useState("");
  const [form, setForm] = useState({ studentId: "", driveId: "", remarks: "" });
  const [open, setOpen] = useState(false);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");

  async function load() {
    try {
      setError("");
      const [apps, studentRows, driveRows] = await Promise.all([
        applicationsApi.list({
          status: status || undefined,
          studentId: studentId || undefined,
          driveId: driveId || undefined,
        }),
        studentsApi.list({}),
        drivesApi.list({}),
      ]);
      setRows(apps);
      setStudents(studentRows);
      setDrives(driveRows);
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  useEffect(() => { load(); }, []);

  async function save(e) {
    e.preventDefault();
    try {
      await applicationsApi.create({
        studentId: Number(form.studentId),
        driveId: Number(form.driveId),
        remarks: form.remarks,
      });
      setOpen(false);
      setNotice("Application submitted.");
      await load();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  async function changeStatus(id, next) {
    try {
      await applicationsApi.updateStatus(id, { status: next });
      setNotice("Status updated.");
      await load();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  async function remove(id) {
    if (!window.confirm("Withdraw this application?")) return;
    try {
      await applicationsApi.remove(id);
      setNotice("Application removed.");
      await load();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  return (
    <>
      <div className="page-head">
        <div>
          <h2>Applications</h2>
          <p className="lede">Track each student from applied through selected or rejected.</p>
        </div>
        <button className="btn btn-gold" type="button" onClick={() => { setForm({ studentId: students[0]?.id || "", driveId: drives[0]?.id || "", remarks: "" }); setOpen(true); }}>
          New application
        </button>
      </div>
      {error && <div className="banner error">{error}</div>}
      {notice && <div className="banner ok">{notice}</div>}
      <div className="toolbar">
        <select value={studentId} onChange={(e) => setStudentId(e.target.value)}>
          <option value="">All students</option>
          {students.map((s) => <option key={s.id} value={s.id}>{s.fullName}</option>)}
        </select>
        <select value={driveId} onChange={(e) => setDriveId(e.target.value)}>
          <option value="">All drives</option>
          {drives.map((d) => <option key={d.id} value={d.id}>{d.companyName} — {d.jobRole}</option>)}
        </select>
        <select value={status} onChange={(e) => setStatus(e.target.value)}>
          <option value="">All statuses</option>
          {APPLICATION_STATUSES.map((s) => <option key={s}>{s}</option>)}
        </select>
        <button className="btn btn-primary" type="button" onClick={load}>Filter</button>
      </div>
      <div className="card table-wrap">
        <table>
          <thead>
            <tr>
              <th>Student</th><th>Drive</th><th>CGPA</th><th>Status</th><th>Applied</th><th></th>
            </tr>
          </thead>
          <tbody>
            {rows.map((a) => (
              <tr key={a.id}>
                <td>{a.studentName}<div className="lede">{a.rollNumber} · {a.branch}</div></td>
                <td>{a.companyName}<div className="lede">{a.jobRole}</div></td>
                <td>{a.cgpa}</td>
                <td>
                  <StatusBadge value={a.status} />
                  <select style={{ marginTop: "0.4rem" }} value={a.status} onChange={(e) => changeStatus(a.id, e.target.value)}>
                    {APPLICATION_STATUSES.map((s) => <option key={s}>{s}</option>)}
                  </select>
                </td>
                <td>{a.appliedAt ? new Date(a.appliedAt).toLocaleString() : ""}</td>
                <td><button className="btn btn-danger" type="button" onClick={() => remove(a.id)}>Delete</button></td>
              </tr>
            ))}
          </tbody>
        </table>
        {!rows.length && <p className="empty">No applications yet.</p>}
      </div>
      {open && (
        <Modal title="Submit application" onClose={() => setOpen(false)}>
          <form className="form-grid" onSubmit={save}>
            <label>Student
              <select value={form.studentId} onChange={(e) => setForm((p) => ({ ...p, studentId: e.target.value }))} required>
                <option value="">Select student</option>
                {students.map((s) => <option key={s.id} value={s.id}>{s.fullName} ({s.branch}, {s.cgpa})</option>)}
              </select>
            </label>
            <label>Drive
              <select value={form.driveId} onChange={(e) => setForm((p) => ({ ...p, driveId: e.target.value }))} required>
                <option value="">Select drive</option>
                {drives.map((d) => <option key={d.id} value={d.id}>{d.companyName} — {d.jobRole}</option>)}
              </select>
            </label>
            <label className="span-2">Remarks<textarea value={form.remarks} onChange={(e) => setForm((p) => ({ ...p, remarks: e.target.value }))} /></label>
            <div className="span-2"><button className="btn btn-primary" type="submit">Submit</button></div>
          </form>
        </Modal>
      )}
    </>
  );
}
