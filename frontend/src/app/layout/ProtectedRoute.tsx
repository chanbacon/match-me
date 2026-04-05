import { Navigate, Outlet } from "react-router-dom";

import { useAuth } from "../providers/AuthContext";

export function ProtectedRoute() {
  const { token } = useAuth();
  if (!token) {
    return <Navigate to="/login" replace />;
  } else {
    return <Outlet />;
  }
}
