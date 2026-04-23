import { Link, useParams } from "react-router-dom";
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";

import Avatar from "../../shared/ui/Avatar";
import Loader from "../../shared/ui/Loader";
import {
  getUserDetails,
  getUserProfile,
  type UserDetails,
} from "./userDetailsService";
import type { ProfileData } from "../../shared/types/user";
import "./UserDetailsPage.css";
import { getChatByOtherUserId, createChat } from "../chat/chatService";
import { useWebSocket } from "../../app/providers/WebSocketContext";
import { getConnections, type ConnectionData } from "../connections/connectionsService";
import Button from "../../shared/ui/Button";
import PageContainer from "../../shared/ui/PageContainer";

export default function UserDetailsPage() {
  const { userId } = useParams();
  const [user, setUser] = useState<UserDetails | null>(null);
  const [profile, setProfile] = useState<ProfileData | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [ connections, setConnections ] = useState<ConnectionData[]>([]);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const { onlineUsers, subscribeToPresence } = useWebSocket();
  const navigate = useNavigate();

  useEffect(() => {
    async function loadUser() {
      if (!userId) {
        setError("User was not found.");
        setIsLoading(false);
        return;
      }

      try {
        setIsLoading(true);
        setError(null);

        const [userDetails, userProfile] = await Promise.all([
          getUserDetails(userId),
          getUserProfile(userId),
        ]);

        setUser(userDetails);
        setProfile(userProfile);
      } catch (err) {
        console.error(err);
        setError("Could not load this profile.");
      } finally {
        setIsLoading(false);
      }
    }

    loadUser();
  }, [userId]);

  useEffect(() => {
    if (!userId) return;
    subscribeToPresence([userId]);
  }, [userId]);

  const isOnline = userId ? onlineUsers.has(userId) : false;

  useEffect(() => {
    getConnections().then(setConnections);
  }, []);

  const connection = connections.find(c =>
    c.initiatorId === userId || c.receiverId === userId
  );
  const canOpenChat = connection?.status === "Accepted";

  async function handleOpenChat(userId: string) {
    if (isSubmitting) return;
    setIsSubmitting(true);
    try {
      let chat = await getChatByOtherUserId(userId);
      if (!chat) {
        chat = await createChat(userId);
      }
      navigate("/chats", { state: {chatId: chat.id} });
    } catch (err) {
      console.error(err);
    } finally {
      setIsSubmitting(false);
    }
  }
 
  if (isLoading) {
    return (
      <main className="user-details-page">
        <div className="user-details-page__loading">
          <Loader />
          <p>Loading profile...</p>
        </div>
      </main>
    );
  }

  if (error || !user) {
    return (
      <main className="user-details-page">
        <section className="user-details-page__empty">
          <p className="user-details-page__badge">Profile</p>
          <h1>Profile unavailable</h1>
          <p>{error ?? "This profile could not be loaded."}</p>
          <Link className="user-details-page__link" to="/recommendations">
            Back to recommendations
          </Link>
        </section>
      </main>
    );
  }

  return (
    <PageContainer>
      <main className="user-details-page">
        <section className="user-details-page__hero">
          <p className="user-details-page__badge">Profile</p>
          <div className="user-details-page__summary">
            <Avatar src={user.profilePictureUrl} alt={user.name} size={96} />
            <div className="user-details-page__name-row">
              <span
                className={`user-details-page__status ${isOnline
                ? "user-details-page__status--online"
                : "user-details-page__status--offline"}`}
              />
              <h1 className="user-details-page__title">{user.name}</h1>
              {canOpenChat && userId && (
              <div className="user-details-page__actions">
                <Button
                  type="button"
                  variant="secondary"
                  onClick={() => handleOpenChat(userId)}
                  disabled={isSubmitting}
                >
                  {isSubmitting ? "Processing..." : "Open Chat"}
                </Button>
              </div>
              )}
            </div>
          </div>
        </section>

        <section className="user-details-page__card">
          <h2>About</h2>
          <p>
            {profile?.aboutMe?.trim()
              ? profile.aboutMe
              : "This user has not added an about me section yet."}
          </p>
        </section>
      </main>
    </PageContainer>
  );
}

