import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { useAuth } from "../providers/AuthContext";
import Button from "../../shared/ui/Button";
import "./AppShell.css";

export default function AppShell() {
  const { logout, token } = useAuth();
  const navigate = useNavigate();

  function handleLogout() {
    logout();
    navigate("/login");
  }

  return (
    <div className="app-shell">
      <header className="app-shell__header">
        <div className="app-shell__header-inner">
          <div className="app-shell__brand">
            <div className="app-shell__logo">M</div>
            <div>
              <h1 className="app-shell__title">MatchMe</h1>
              <p className="app-shell__subtitle">Ride-sharing made easier</p>
            </div>
          </div>

          {token && (
            <div className="app-shell__nav-wrap">
              <nav className="app-shell__nav">
                <NavLink
                  to="/recommendations"
                  className={({ isActive }) =>
                    `app-shell__link ${isActive ? "app-shell__link--active" : ""}`
                  }
                >
                  Recommendations
                </NavLink>

                <NavLink
                  to="/connections"
                  className={({ isActive }) =>
                    `app-shell__link ${isActive ? "app-shell__link--active" : ""}`
                  }
                >
                  Connections
                </NavLink>

                <NavLink
                  to="/connection-requests"
                  className={({ isActive }) =>
                    `app-shell__link ${isActive ? "app-shell__link--active" : ""}`
                  }
                >
                  Requests
                </NavLink>

                <NavLink
                  to="/profile"
                  className={({ isActive }) =>
                    `app-shell__link ${isActive ? "app-shell__link--active" : ""}`
                  }
                >
                  Profile
                </NavLink>

                <NavLink
                  to="/chats"
                  className={({ isActive }) =>
                    `app-shell__link ${isActive ? "app-shell__link--active" : ""}`
                  }
                >
                  Chats
                </NavLink>
              </nav>

              <Button type="button" variant="secondary" onClick={handleLogout}>
                Logout
              </Button>
            </div>
          )}
        </div>
      </header>

      <main className="app-shell__main">
        <div className="app-shell__content">
          <Outlet />
        </div>
      </main>
    </div>
  );
}