import { Link } from "react-router-dom";

export default function NotFoundPage() {
  return (
    <main
      style={{
        minHeight: "100vh",
        display: "grid",
        placeItems: "center",
        padding: "24px",
        background:
          "linear-gradient(180deg, #f8fbff 0%, #eef4ff 50%, #ffffff 100%)",
      }}
    >
      <section
        style={{
          maxWidth: 520,
          width: "100%",
          textAlign: "center",
          background: "#fff",
          border: "1px solid #e5e7eb",
          borderRadius: 24,
          padding: "40px 28px",
          boxShadow: "0 20px 50px rgba(15, 23, 42, 0.08)",
        }}
      >
        <p
          style={{
            margin: "0 0 12px",
            fontSize: 14,
            fontWeight: 700,
            color: "#2563eb",
            letterSpacing: "0.08em",
          }}
        >
          ERROR 404
        </p>

        <h1
          style={{
            margin: "0 0 16px",
            fontSize: "clamp(2rem, 5vw, 3rem)",
            lineHeight: 1.1,
            color: "#111827",
          }}
        >
          Page not found
        </h1>

        <p
          style={{
            margin: "0 0 28px",
            color: "#6b7280",
            lineHeight: 1.7,
            fontSize: 16,
          }}
        >
          The page you are looking for does not exist or may have been moved.
        </p>

        <Link to="/">
          <button
            type="button"
            style={{
              padding: "12px 18px",
              border: "none",
              borderRadius: 10,
              background: "#2563eb",
              color: "#fff",
              fontWeight: 600,
              cursor: "pointer",
            }}
          >
            Go back home
          </button>
        </Link>
      </section>
    </main>
  );
}