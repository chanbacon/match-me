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
  musicGenre: MusicGenre;
  travelPattern: TravelPattern;
  talkativeLevel: number;
  latitude: string;
  longitude: string;
  cities: string[];
};

export type CreateBioRequest = {
  gender: Gender;
  role: Role;
  musicGenre: MusicGenre;
  travelPattern: TravelPattern;
  talkativeLevel: number;
  latitude: string;
  longitude: string;
  cities: string[];
};

export type UpdateBioRequest = Partial<CreateBioRequest>;