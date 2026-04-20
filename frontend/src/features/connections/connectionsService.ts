import apiClient from "../../shared/api/apiClient";

export type ConnectionStatus =
  | "Pending"
  | "Accepted"
  | "Rejected"
  | "Disconnected";

export type ConnectionData = {
  id: string;
  initiatorId: string;
  receiverId: string;
  status: ConnectionStatus;
  initiatedAt?: string;
  acceptedAt?: string | null;
  rejectedAt?: string | null;
};

type UserGet = {
  id: string;
  name?: string | null;
  profilePictureUri?: string | null;
};

export type ConnectionCardData = ConnectionData & {
  otherUser: {
    id: string;
    name: string;
    profilePictureUrl?: string | null;
  };
};

function getConnectionsUrl(): string {
  return "/connections"; // ✅ FIX
}

export async function getUserById(userId: string) {
  const res = await apiClient.get<UserGet>(`/users/${userId}`); // ✅ FIX

  return {
    id: res.data.id,
    name: res.data.name ?? "Unknown user",
    profilePictureUrl: res.data.profilePictureUri
      ? `http://localhost:8080/api/images/${res.data.profilePictureUri}`
      : null,
  };
}

export async function getConnections(): Promise<ConnectionData[]> {
  const res = await apiClient.get<ConnectionData[]>(getConnectionsUrl());
  return res.data;
}

export async function getConnectionCards(
  currentUserId: string
): Promise<ConnectionCardData[]> {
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

export async function acceptConnection(connectionId: string): Promise<void> {
  await apiClient.patch(`${getConnectionsUrl()}/${connectionId}`, {
    status: "Accepted",
  });
}

export async function rejectConnection(connectionId: string): Promise<void> {
  await apiClient.patch(`${getConnectionsUrl()}/${connectionId}`, {
    status: "Rejected",
  });
}

export async function disconnectConnection(connectionId: string): Promise<void> {
  await apiClient.patch(`${getConnectionsUrl()}/${connectionId}`, {
    status: "Disconnected",
  });
}
