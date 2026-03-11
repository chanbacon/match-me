export type User = {
  id: number;
  name: string;
  profilePictureUrl: string | null;
};

export type ProfileData = {
  name?: string;
  aboutMe?: string;
  city?: string;
  profilePictureUrl?: string;
  gender?: string;
  interests?: string;
  musicGenre?: string;
  talkativeLevel?: string;
  travelPattern?: string;
  preferredGender?: string;
  preferredRoles?: string;
  radius?: string;
};