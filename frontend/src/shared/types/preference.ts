import type { Gender, Role } from "./bio";

export type PreferenceData = {
  id: string;
  genders: Gender[];
  roles: Role[];
  radius: number;
};

export type CreatePreferenceRequest = {
  genders: Gender[];
  roles: Role[];
  radius: number;
};

export type UpdatePreferenceRequest = Partial<CreatePreferenceRequest>;