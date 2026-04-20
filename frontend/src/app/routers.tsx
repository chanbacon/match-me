import { createBrowserRouter } from "react-router-dom";

import { ProtectedRoute } from "./layout/ProtectedRoute";
import { RequireProfileComplete } from "./layout/RequireProfileComplete";
import AppShell from "./layout/AppShell";

import HomePage from "../features/pages/HomePage";
import LoginPage from "../features/auth/LoginPage";
import RegisterPage from "../features/auth/RegisterPage";
import ProfilePage from "../features/profile/ProfilePage";
import RecommendationsPage from "../features/recommendations/RecommendationsPage";
import ConnectionsPage from "../features/connections/ConnectionsPage";
import ConnectionRequestPage from "../features/connections/ConnectionRequestPage";
import ChatPage from "../features/chat/ChatPage";
import UserDetailsPage from "../features/users/UserDetailsPage";
import NotFoundPage from "../features/pages/NotFoundPage";

export const router = createBrowserRouter([
  { path: "/", element: <HomePage /> },
  { path: "/register", element: <RegisterPage /> },
  { path: "/login", element: <LoginPage /> },
  {
    element: <ProtectedRoute />,
    children: [
      {
        element: <AppShell />,
        children: [
          { path: "profile", element: <ProfilePage /> },
          {
            element: <RequireProfileComplete />,
            children: [
              { path: "recommendations", element: <RecommendationsPage /> },
              { path: "connections", element: <ConnectionsPage /> },
              { path: "connection-requests", element: <ConnectionRequestPage /> },
              { path: "users/:userId", element: <UserDetailsPage /> },
              { path: "chats", element: <ChatPage /> },
            ],
          },
        ],
      },
      { path: "*", element: <NotFoundPage /> },
    ],
  },
  { path: "*", element: <NotFoundPage /> },
]);
