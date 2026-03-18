import type {
  Gender,
  Role,
  MusicGenre,
  TravelPattern,
} from "./bio";

export type PreferenceData = {
  id: string;
  genders: Gender[];
  roles: Role[];
  radius: number;
  travelPatterns: TravelPattern[];
  musicGenres: MusicGenre[];
  talkativeLevel: number;
};

export type CreatePreferenceRequest = {
  genders: Gender[];
  roles: Role[];
  radius: number;
  travelPatterns: TravelPattern[];
  musicGenres: MusicGenre[];
  talkativeLevel: number;
};

export type UpdatePreferenceRequest = Partial<CreatePreferenceRequest>;