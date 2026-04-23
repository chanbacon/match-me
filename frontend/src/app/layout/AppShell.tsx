import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { useAuth } from "../providers/AuthContext";

const linkStyle = {
  textDecoration: "none",
  padding: "8px 12px",
  borderRadius: "8px",
  color: "#222",
};

const activeLinkStyle = {
  backgroundColor: "#e9ecef",
  fontWeight: 600,
};

export default function AppShell() {
  const { logout, isAuthenticated } = useAuth();
  const navigate = useNavigate();

  function handleLogout() {
    logout();
    navigate("/login");
  }

  return (
    <div
      style={{
        height: "100vh",
        display: "grid",
        gridTemplateRows: "auto minmax(0, 1fr)",
        background: "#f8f9fa",
      }}
    >
      <header
        style={{
          borderBottom: "1px solid #dee2e6",
          background: "#fff",
          padding: "16px 24px",
        }}
      >
        <div
          style={{
            maxWidth: 1100,
            margin: "0 auto",
            display: "flex",
            justifyContent: "space-between",
            alignItems: "center",
            gap: 16,
            flexWrap: "wrap",
          }}
        >
          <h1 style={{ margin: 0, fontSize: "1.25rem" }}>MatchMe</h1>

          {isAuthenticated && (
            <nav
              style={{
                display: "flex",
                alignItems: "center",
                gap: 8,
                flexWrap: "wrap",
              }}
            >
              <NavLink
                to="/recommendations"
                style={({ isActive }) => ({
                  ...linkStyle,
                  ...(isActive ? activeLinkStyle : {}),
                })}
              >
                Recommendations
              </NavLink>

              <NavLink
                to="/connections"
                style={({ isActive }) => ({
                  ...linkStyle,
                  ...(isActive ? activeLinkStyle : {}),
                })}
              >
                Connections
              </NavLink>

              <NavLink
                to="/connection-requests"
                style={({ isActive }) => ({
                  ...linkStyle,
                  ...(isActive ? activeLinkStyle : {}),
                })}
              >
                Requests
              </NavLink>

              <NavLink
                to="/profile"
                style={({ isActive }) => ({
                  ...linkStyle,
                  ...(isActive ? activeLinkStyle : {}),
                })}
              >
                Profile
              </NavLink>

              <NavLink
                to="/chats"
                style={({ isActive }) => ({
                  ...linkStyle,
                  ...(isActive ? activeLinkStyle : {}),
                })}
              >
                Chats
              </NavLink>

              <button
                type="button"
                onClick={handleLogout}
                style={{
                  marginLeft: 8,
                  padding: "8px 12px",
                  borderRadius: 8,
                  border: "1px solid #ced4da",
                  background: "#fff",
                  cursor: "pointer",
                }}
              >
                Logout
              </button>
            </nav>
          )}
        </div>
      </header>

      <main style={{ 
        padding: "24px",
        overflow: "hidden",
        display: "flex",
        flexDirection: "column",
        minHeight: 0 }}>
        <div style={{ 
          maxWidth: "100%", margin: "0 auto", width: "100%", height: "100%", display: "flex", flexDirection: "column" }}>
          <Outlet />
        </div>
      </main>
    </div>
  );
}