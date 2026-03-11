  import { useNavigate } from "react-router-dom";
  import { useAuth } from "../../../app/providers/AuthContext";

  export default function LogoutButton() {
    const { logout } = useAuth();
    const navigate = useNavigate();

    function handleLogout() {
      logout();
      navigate("/login", { replace: true});
    }

    return (
      <button onClick={handleLogout}>Logout</button>
    )
  }