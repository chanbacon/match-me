import { useState } from "react";
import { useNavigate } from "react-router-dom";
import axios from "axios";

import * as authService from "./authService";
import Button from "../../shared/ui/Button";
import "./auth.css"

export default function RegisterPage() {
  const navigate = useNavigate();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(false); 
  
  async function handleSubmit(e:React.FormEvent<HTMLFormElement>) {  
    e.preventDefault();
    try {
      setIsLoading(true);
      await authService.register(email, password);
      navigate("/login");
    } catch (err) {
      if (axios.isAxiosError(err)) {
        if (err.response?.status === 409) {
          setError("Email already registered");
        } else {
          setError("Something went wrong");
        }
      } else if (err instanceof Error) {
        setError(err.message) 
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
            <h1>Register</h1>
            <p>Find matches and connections</p>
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
                autoComplete="new-password"
                onChange={(e) => {
                  setPassword(e.target.value)
                  setError(null);
                }} />
            </div>
            <div className="auth-form__actions">      
              <Button type="submit" disabled={isLoading}>
                {isLoading ? "Registering..." : "Register"}
              </Button>
            </div>
          </form>
        </div>
      </section>
    </main>
  )
};