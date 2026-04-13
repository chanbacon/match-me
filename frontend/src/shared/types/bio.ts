export type Gender = "Male" | "Female" | "Other";

export type Role = "Driver" | "Passenger" | "Both";

export type MusicGenre =
  | "Rock"
  | "Metal"
  | "Pop"
  | "Jazz"
  | "Rap"
  | "Classical";

export type TravelPattern =
  | "Daily"
  | "Hybrid"
  | "Weekend"
  | "Flexible"
  | "EventBased";

export type BioData = {
  id: string;
  gender: Gender;
  role: Role;
  musicGenres: MusicGenre[];
  travelPatterns: TravelPattern[];
  talkativeLevel: number;
  latitude: number;
  longitude: number;
  frequentDestinations: string[];
};

export type CreateBioRequest = {
  gender: Gender;
  role: Role;
  musicGenres: MusicGenre[];
  travelPatterns: TravelPattern[];
  talkativeLevel: number;
  latitude: number;
  longitude: number;
  frequentDestinations: string[];
};

export type UpdateBioRequest = Partial<CreateBioRequest>;