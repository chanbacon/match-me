export type User = {
  id: number;
  name: string;
  profilePictureUrl: string | null;
};

export type ProfileData = {
  name?: string;
  aboutMe?: string;
  profilePictureUrl?: string;
};