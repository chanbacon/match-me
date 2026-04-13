import { useState } from "react";
import { useNavigate } from "react-router-dom";
import axios from "axios";

import { useAuth } from "../../app/providers/AuthContext";
import * as authService from "./authService";


export default function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(false);

  async function handleSubmit(e: React.FormEvent<HTMLFormElement>) {  
    e.preventDefault();
    try {
      setIsLoading(true);

      const res = await authService.login(email, password);
      console.log(res);

      login(res.accessToken);    
      navigate("/recommendations");   
      
    } catch (err) {
      if (axios.isAxiosError(err)) {
        if (err.response?.status === 401) {
          setError("Invalid email or password");
        } else {
          setError("Something went wrong");
        }
      } else if (err instanceof Error) {
        setError(err.message);
      } else {
        setError("Something went wrong");
      }
    } finally {
      setIsLoading(false);
    }
  }

  return (
  <form onSubmit={handleSubmit}>
    {error && <p role="alert">{error}</p>}
    <label htmlFor="email">Email</label>
    <input id="email"
           type="email" 
           value={email} 
           required
           autoComplete="username"
           onChange={(e) => {
            setEmail(e.target.value);
            setError(null);
           }} />
    <label htmlFor="password">Password</label>
    <input id="password"
           type="password" 
           value={password} 
           required
           autoComplete="current-password"
           onChange={(e) => {
            setPassword(e.target.value)
            setError(null);
           }} />
    <button type="submit"
            disabled={isLoading}>
      { isLoading ? "Logging in..." : "Login"}
    </button>
  </form>
  )
};