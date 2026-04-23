import { useState } from "react";
import { useNavigate } from "react-router-dom";
import axios from "axios";

import { useAuth } from "../../app/providers/AuthContext";
import * as authService from "./authService";
import Button from "../../shared/ui/Button";
import "./auth.css";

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

      await login(res.accessToken);    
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
    <main className="auth-page">
      <section className="auth-page__hero">
        <div className="auth-page__content"> 
          <div className="auth-page__hero-text">
            <h1>Log in</h1>
            <p>Access your matches and connections</p>
          </div>
          <form className="auth-form" onSubmit={handleSubmit}>  
            {error && <p className="auth-form__message auth-form__message--error">{error}</p>}
            <div className="auth-form__field">
              <label className="auth-form__label" htmlFor="email">Email</label>
              <input className="auth-form__input" 
                id="email"
                type="email" 
                value={email} 
                required
                autoComplete="username"
                onChange={(e) => {
                  setEmail(e.target.value);
                  setError(null);
                }} />
            </div>
            <div className="auth-form__field">
              <label className="auth-form__label" htmlFor="password">Password</label>
              <input className="auth-form__input" 
                id="password"
                type="password" 
                value={password} 
                minLength={6}
                required
                autoComplete="current-password"
                onChange={(e) => {
                  setPassword(e.target.value)
                  setError(null);
                }} />
            </div>
            <div className="auth-form__actions">
              <Button type="submit" disabled={isLoading}>
                { isLoading ? "Logging in..." : "Login"}
              </Button>
            </div>
          </form>
        </div>
      </section>
    </main> 
  )
};
