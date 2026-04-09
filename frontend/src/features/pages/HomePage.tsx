import { Link } from "react-router-dom";
import "./HomePage.css";
import { useAuth } from "../../app/providers/AuthContext";

export default function HomePage() {
  const { me, isAuthenticated, isLoading } = useAuth();
  const isProfileComplete = !!me?.bioId && !!me?.profileId && !!me?.preferenceId

  return (
    <main className="home">
      <section className="home__hero">
        <div>
          <div className="home__badge">Ride-sharing made easier</div>

          <h1 className="home__title">
            Find the right people to{" "}
            <span className="home__highlight">share your ride</span> with
          </h1>

          <p className="home__description">
            MatchMe helps drivers and passengers connect based on route,
            preferences, travel style and compatibility. Travel smarter, save
            money and meet the right people along the way.
          </p>

          <div className="home__actions">
            {isLoading ? (
              <p className="home__loading">Loading...</p>
            ) : isAuthenticated ? (
              isProfileComplete ? (
                <Link to="/recommendations">
                  <button className="btn btn--primary" type="button">
                    View recommendations
                  </button>
                </Link>
              ) : (
                <Link to="/profile">
                  <button className="btn btn--primary" type="button">
                    Complete profile
                  </button>
                </Link>
              )
            ) : (
              <>
                <Link to="/register">
                  <button className="btn btn--primary" type="button">
                    Get started
                  </button>
                </Link>

                <Link to="/login">
                  <button className="btn btn--secondary" type="button">
                    Log in
                  </button>
                </Link>
              </>
            )}
          </div>

          <div className="home__features">
            <span>✓ Driver & passenger matching</span>
            <span>✓ Preference-based recommendations</span>
            <span>✓ Easy connections</span>
          </div>
        </div>

        <div className="home__card">
          <div className="home__card-top">
            <p className="home__card-label">Example match</p>
            <h3>Tallinn → Tartu</h3>
            <p>
              Connect with people heading in the same direction and choose the
              travel style that fits you best.
            </p>
          </div>

          <div className="home__steps">
            <div className="home__step">
              <strong>Set your profile</strong>
              <p>
                Choose your role, travel habits, music taste and preferred
                destinations.
              </p>
            </div>

            <div className="home__step">
              <strong>Get matched</strong>
              <p>
                Receive recommendations based on compatibility and distance.
              </p>
            </div>

            <div className="home__step">
              <strong>Start connecting</strong>
              <p>
                Send requests, manage connections and prepare your next shared
                ride.
              </p>
            </div>
          </div>
        </div>
      </section>

      <section className="home__how">
        <h2>How it works</h2>

        <div className="home__grid">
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
            <article key={item.title} className="home__how-card">
              <h3>{item.title}</h3>
              <p>{item.text}</p>
            </article>
          ))}
        </div>
      </section>
    </main>
  );
}