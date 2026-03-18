export type User = {
  id: string;
  name: string | null;
  profilePictureUrl: string | null;
};

export type ProfileData = {
  id: string;
  aboutMe: string;
};

export type UpdateProfileRequest = {
  aboutMe: string;
};