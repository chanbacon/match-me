import type { Gender, Role } from "./bio";

export type PreferenceData = {
  id: string;
  genders: Gender[];
  role: Role;
  radius: number;
};

export type CreatePreferenceRequest = {
  genders: Gender[];
  role: Role;
  radius: number;
};

export type UpdatePreferenceRequest = Partial<CreatePreferenceRequest>;