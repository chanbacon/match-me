import { Navigate, Outlet } from "react-router-dom";
import { useMe } from "../../shared/hooks/useMe";

export function ProtectedRoute() {
  const { data: me, isLoading, error } = useMe();
  if (isLoading) {
    return null;
  }
  if (error || !me) {
    return <Navigate to="/login" replace />;
  }
  
  return <Outlet />;
}