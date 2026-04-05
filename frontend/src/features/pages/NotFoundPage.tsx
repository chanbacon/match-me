import { Link } from "react-router-dom";
import "./NotFoundPage.css";

export default function NotFoundPage() {
  return (
    <main className="not-found">
      <section className="not-found__card">
        <p className="not-found__label">ERROR 404</p>

        <h1 className="not-found__title">Page not found</h1>

        <p className="not-found__description">
          The page you are looking for does not exist or may have been moved.
        </p>

        <Link to="/">
          <button type="button" className="not-found__button">
            Go back home
          </button>
        </Link>
      </section>
    </main>
  );
}