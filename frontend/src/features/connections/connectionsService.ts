import apiClient from "../../shared/api/apiClient";

export type ConnectionStatus = "Pending" | "Accepted" | "Rejected";

export type ConnectionData = {
  id: string;
  initiatorId: string;
  receiverId: string;
  status: ConnectionStatus;
  initiatedAt?: string;
  acceptedAt?: string | null;
  removedAt?: string | null;
};

type UserGet = {
  id: string;
  name?: string | null;
  profilePictureUrl?: string | null;
};

export type ConnectionCardData = ConnectionData & {
  otherUser: {
    id: string;
    name: string;
    profilePictureUrl?: string | null;
  };
};

function getUserIdFromToken(): string {
  const token = localStorage.getItem("token");

  if (!token) {
    throw new Error("Missing authentication token");
  }

  try {
    const payload = token.split(".")[1];
    if (!payload) {
      throw new Error("Invalid token");
    }

    const decoded = JSON.parse(atob(payload));
    if (!decoded.sub) {
      throw new Error("Token subject is missing");
    }

    return decoded.sub;
  } catch {
    throw new Error("Invalid token");
  }
}

function getConnectionsUrl(): string {
  const userId = getUserIdFromToken();
  return `/api/users/${userId}/connections`;
}

export function getCurrentUserId(): string {
  return getUserIdFromToken();
}

export async function getUserById(userId: string) {
  const res = await apiClient.get<UserGet>(`/api/users/${userId}`);

  return {
    id: res.data.id,
    name: res.data.name ?? "Unknown user",
    profilePictureUrl: res.data.profilePictureUrl ?? null,
  };
}

export async function getConnections(): Promise<ConnectionData[]> {
  const res = await apiClient.get<ConnectionData[]>(getConnectionsUrl());
  return res.data;
}

export async function getConnectionCards(): Promise<ConnectionCardData[]> {
  const currentUserId = getCurrentUserId();
  const connections = await getConnections();

  const cards = await Promise.all(
    connections.map(async (connection) => {
      const otherUserId =
        connection.initiatorId === currentUserId
          ? connection.receiverId
          : connection.initiatorId;

      const otherUser = await getUserById(otherUserId);

      return {
        ...connection,
        otherUser,
      };
    })
  );

  return cards;
}

export async function acceptConnection(connectionId: string) {
  const res = await apiClient.patch<ConnectionData>(
    `${getConnectionsUrl()}/${connectionId}`,
    { status: "Accepted" }
  );
  return res.data;
}

export async function rejectConnection(connectionId: string) {
  const res = await apiClient.patch<ConnectionData>(
    `${getConnectionsUrl()}/${connectionId}`,
    { status: "Rejected" }
  );
  return res.data;
}

export async function deleteConnection(connectionId: string) {
  await apiClient.delete(`${getConnectionsUrl()}/${connectionId}`);
}