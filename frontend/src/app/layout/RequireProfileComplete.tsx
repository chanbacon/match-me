import { Navigate, Outlet } from "react-router-dom";
import { useMe } from "../../shared/hooks/useMe";

export function RequireProfileComplete() {
  const { data: me, isLoading, error } = useMe();

  if (isLoading) {
    return null;
  }

  if (error || !me) {
    return <Navigate to="/login" replace />;
  }
  
  if (!me?.bioId || !me?.profileId || !me?.preferenceId) {
    // return <Navigate to="/profile" replace /> (temporarily remove profile guard)
    return <Outlet />
  }
  
  return <Outlet />;
}