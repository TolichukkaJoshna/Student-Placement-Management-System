import { NavLink, Route, Routes } from "react-router-dom";
import Dashboard from "./pages/Dashboard.jsx";
import Students from "./pages/Students.jsx";
import Companies from "./pages/Companies.jsx";
import Drives from "./pages/Drives.jsx";
import Applications from "./pages/Applications.jsx";

const links = [
  ["/", "Dashboard"],
  ["/students", "Students"],
  ["/companies", "Companies"],
  ["/drives", "Drives"],
  ["/applications", "Applications"],
];

export default function App() {
  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div>
          <div className="brand-kicker">Career Services</div>
          <h1 className="brand-title">Campus Placement Office</h1>
        </div>
        <nav className="nav-links">
          {links.map(([to, label]) => (
            <NavLink key={to} to={to} end={to === "/"}>
              {label}
            </NavLink>
          ))}
        </nav>
        <div className="sidebar-foot">Live data from Spring Boot and MySQL. No mock records.</div>
      </aside>
      <main className="main">
        <Routes>
          <Route path="/" element={<Dashboard />} />
          <Route path="/students" element={<Students />} />
          <Route path="/companies" element={<Companies />} />
          <Route path="/drives" element={<Drives />} />
          <Route path="/applications" element={<Applications />} />
        </Routes>
      </main>
    </div>
  );
}
