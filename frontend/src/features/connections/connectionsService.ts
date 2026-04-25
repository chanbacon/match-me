import apiClient from "../../shared/api/apiClient";

export type ConnectionStatus =
  | "Pending"
  | "Accepted"
  | "Rejected";

export type ConnectionData = {
  id: string;
  initiatorId: string;
  receiverId: string;
  status: ConnectionStatus;
  initiatedAt?: string;
  acceptedAt?: string | null;
  rejectedAt?: string | null;
};

type ConnectionPreviewData = {
  id: string;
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
  return "/connections";
}

export async function getUserById(userId: string | undefined) {
  if (!userId) {
    throw new Error("Cannot fetch user without a user id.");
  }

  const res = await apiClient.get<UserGet>(`/users/${userId}`);

  return {
    id: res.data.id,
    name: res.data.name ?? "Unknown user",
    profilePictureUrl: res.data.profilePictureUri
      ? import.meta.env.VITE_API_URL + `/api/images/${res.data.profilePictureUri}`
      : null,
  };
}

export async function getConnections(): Promise<ConnectionData[]> {
  const res = await apiClient.get<ConnectionPreviewData[]>(getConnectionsUrl());
  return Promise.all(
    res.data.map((connection) => getConnectionById(connection.id))
  );
}

async function getConnectionById(connectionId: string): Promise<ConnectionData> {
  const res = await apiClient.get<ConnectionData>(
    `${getConnectionsUrl()}/${connectionId}`
  );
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
    status: "Rejected",
  });
}
