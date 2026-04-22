export type User = {
  id: string;
  name: string;
  email?: string | null;
  profilePictureUri: string;
  accountId: string;
  bioId?: string | null;
  profileId: string | null;
  preferenceId: string | null;
  connections: string[];
};

export type ProfileData = {
  id: string;
  aboutMe: string;
};

export type UpdateProfileRequest = {
  aboutMe: string;
};

export type UpdateUserRequest = {
  name: string;
};
