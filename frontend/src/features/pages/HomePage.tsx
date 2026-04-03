import { Link } from "react-router-dom";
import { useAuth } from "../../app/providers/AuthContext";

export default function HomePage() {
  const { token } = useAuth();

  return (
    <main
      style={{
        minHeight: "100vh",
        background:
          "linear-gradient(180deg, #f8fbff 0%, #eef4ff 50%, #ffffff 100%)",
        color: "#1f2937",
      }}
    >
      <section
        style={{
          maxWidth: 1100,
          margin: "0 auto",
          padding: "72px 24px 48px",
          display: "grid",
          gridTemplateColumns: "repeat(auto-fit, minmax(320px, 1fr))",
          gap: 40,
          alignItems: "center",
        }}
      >
        <div>
          <div
            style={{
              display: "inline-block",
              padding: "8px 14px",
              borderRadius: 999,
              background: "#dbeafe",
              color: "#1d4ed8",
              fontWeight: 600,
              fontSize: 14,
              marginBottom: 20,
            }}
          >
            Ride-sharing made easier
          </div>

          <h1
            style={{
              fontSize: "clamp(2.3rem, 5vw, 4rem)",
              lineHeight: 1.1,
              margin: "0 0 20px",
            }}
          >
            Find the right people to{" "}
            <span style={{ color: "#2563eb" }}>share your ride</span> with
          </h1>

          <p
            style={{
              fontSize: 18,
              lineHeight: 1.7,
              color: "#4b5563",
              maxWidth: 620,
              margin: "0 0 28px",
            }}
          >
            MatchMe helps drivers and passengers connect based on route,
            preferences, travel style and compatibility. Travel smarter, save
            money and meet the right people along the way.
          </p>

          <div
            style={{
              display: "flex",
              gap: 12,
              flexWrap: "wrap",
              marginBottom: 28,
            }}
          >
            {token ? (
              <>
                <Link to="/recommendations">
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
                    View recommendations
                  </button>
                </Link>

                <Link to="/profile">
                  <button
                    type="button"
                    style={{
                      padding: "12px 18px",
                      border: "1px solid #cbd5e1",
                      borderRadius: 10,
                      background: "#fff",
                      color: "#111827",
                      fontWeight: 600,
                      cursor: "pointer",
                    }}
                  >
                    Complete profile
                  </button>
                </Link>
              </>
            ) : (
              <>
                <Link to="/register">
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
                    Get started
                  </button>
                </Link>

                <Link to="/login">
                  <button
                    type="button"
                    style={{
                      padding: "12px 18px",
                      border: "1px solid #cbd5e1",
                      borderRadius: 10,
                      background: "#fff",
                      color: "#111827",
                      fontWeight: 600,
                      cursor: "pointer",
                    }}
                  >
                    Log in
                  </button>
                </Link>
              </>
            )}
          </div>

          <div
            style={{
              display: "flex",
              gap: 24,
              flexWrap: "wrap",
              color: "#475569",
              fontSize: 15,
            }}
          >
            <span>✓ Driver & passenger matching</span>
            <span>✓ Preference-based recommendations</span>
            <span>✓ Easy connections</span>
          </div>
        </div>

        <div
          style={{
            background: "#ffffff",
            border: "1px solid #e5e7eb",
            borderRadius: 24,
            padding: 24,
            boxShadow: "0 20px 50px rgba(15, 23, 42, 0.08)",
          }}
        >
          <div
            style={{
              background: "#eff6ff",
              borderRadius: 18,
              padding: 20,
              marginBottom: 18,
            }}
          >
            <p
              style={{
                margin: "0 0 8px",
                fontSize: 14,
                color: "#2563eb",
                fontWeight: 700,
              }}
            >
              Example match
            </p>
            <h3 style={{ margin: "0 0 10px", fontSize: 22 }}>
              Tallinn → Tartu
            </h3>
            <p style={{ margin: 0, color: "#475569", lineHeight: 1.6 }}>
              Connect with people heading in the same direction and choose the
              travel style that fits you best.
            </p>
          </div>

          <div
            style={{
              display: "grid",
              gap: 14,
            }}
          >
            <div
              style={{
                padding: 16,
                border: "1px solid #e5e7eb",
                borderRadius: 14,
                background: "#fff",
              }}
            >
              <strong>Set your profile</strong>
              <p style={{ margin: "8px 0 0", color: "#6b7280" }}>
                Choose your role, travel habits, music taste and preferred
                destinations.
              </p>
            </div>

            <div
              style={{
                padding: 16,
                border: "1px solid #e5e7eb",
                borderRadius: 14,
                background: "#fff",
              }}
            >
              <strong>Get matched</strong>
              <p style={{ margin: "8px 0 0", color: "#6b7280" }}>
                Receive recommendations based on compatibility and distance.
              </p>
            </div>

            <div
              style={{
                padding: 16,
                border: "1px solid #e5e7eb",
                borderRadius: 14,
                background: "#fff",
              }}
            >
              <strong>Start connecting</strong>
              <p style={{ margin: "8px 0 0", color: "#6b7280" }}>
                Send requests, manage connections and prepare your next shared
                ride.
              </p>
            </div>
          </div>
        </div>
      </section>

      <section
        style={{
          maxWidth: 1100,
          margin: "0 auto",
          padding: "16px 24px 72px",
        }}
      >
        <h2
          style={{
            fontSize: 30,
            margin: "0 0 20px",
          }}
        >
          How it works
        </h2>

        <div
          style={{
            display: "grid",
            gridTemplateColumns: "repeat(auto-fit, minmax(220px, 1fr))",
            gap: 18,
          }}
        >
          {[
            {
              title: "1. Create your profile",
              text: "Tell the app whether you are a driver, passenger or both, and set up your travel preferences.",
            },
            {
              title: "2. Define your preferences",
              text: "Choose who you want to ride with and how far you are willing to travel.",
            },
            {
              title: "3. Review recommendations",
              text: "Browse suggested matches and find people who fit your route and style.",
            },
            {
              title: "4. Connect and ride",
              text: "Send connection requests and start building your ride-sharing network.",
            },
          ].map((item) => (
            <article
              key={item.title}
              style={{
                background: "#fff",
                border: "1px solid #e5e7eb",
                borderRadius: 18,
                padding: 20,
                boxShadow: "0 10px 24px rgba(15, 23, 42, 0.05)",
              }}
            >
              <h3 style={{ marginTop: 0, marginBottom: 10 }}>{item.title}</h3>
              <p style={{ margin: 0, color: "#6b7280", lineHeight: 1.6 }}>
                {item.text}
              </p>
            </article>
          ))}
        </div>
      </section>
    </main>
  );
}