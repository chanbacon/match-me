import { useEffect, useState } from "react";
import AvatarUpload from "./components/AvatarUpload";
import ProfileForm from "./components/ProfileForm";

import BioForm from "../bio/BioForm";
import {
  getUserBio,
  createUserBio,
  replaceUserBio,
} from "../bio/bioService";

import PreferenceForm from "../preference/PreferenceForm";
import {
  getUserPreference,
  createUserPreference,
  replaceUserPreference,
} from "../preference/preferenceService";

import {
  getMyProfile,
  createMyProfile,
  updateMyProfile,
  uploadMyAvatar,
  getCities,
  type CityData,
} from "./profileService";

import type { BioData, CreateBioRequest } from "../../shared/types/bio";
import type { ProfileData, UpdateProfileRequest } from "../../shared/types/user";
import type {
  PreferenceData,
  CreatePreferenceRequest,
} from "../../shared/types/preference";

import Button from "../../shared/ui/Button";
import Card from "../../shared/ui/Card";
import Loader from "../../shared/ui/Loader";
import "./ProfilePage.css";

export default function ProfilePage() {
  const [bio, setBio] = useState<BioData | null>(null);
  const [profile, setProfile] = useState<ProfileData | null>(null);
  const [preference, setPreference] = useState<PreferenceData | null>(null);
  const [cities, setCities] = useState<CityData[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    async function load() {
      try {
        const results = await Promise.allSettled([
          getUserBio(),
          getMyProfile(),
          getUserPreference(),
          getCities(),
        ]);

        const [bioResult, profileResult, preferenceResult, citiesResult] = results;

        if (bioResult.status === "fulfilled") {
          setBio(bioResult.value);
        } else {
          console.error("Failed to load bio", bioResult.reason);
        }

        if (profileResult.status === "fulfilled") {
          setProfile(profileResult.value);
        } else {
          console.error("Failed to load profile", profileResult.reason);
        }

        if (preferenceResult.status === "fulfilled") {
          setPreference(preferenceResult.value);
        } else {
          console.error("Failed to load preference", preferenceResult.reason);
        }

        if (citiesResult.status === "fulfilled") {
          setCities(citiesResult.value);
        } else {
          console.error("Failed to load cities", citiesResult.reason);
        }
      } finally {
        setIsLoading(false);
      }
    }

    load();
  }, []);

  async function handleBioSave(data: CreateBioRequest) {
    try {
      if (!bio) {
        const created = await createUserBio(data);
        setBio(created);
      } else {
        const updated = await replaceUserBio(data);
        setBio(updated);
      }
    } catch (error) {
      console.error("Failed to save bio", error);
    }
  }

  async function handleProfileSave(data: UpdateProfileRequest) {
    try {
      if (!profile) {
        const created = await createMyProfile(data);
        setProfile(created);
      } else {
        const updated = await updateMyProfile(data);
        setProfile(updated);
      }
    } catch (error) {
      console.error("Failed to save profile", error);
    }
  }

  async function handlePreferenceSave(data: CreatePreferenceRequest) {
    try {
      if (!preference) {
        const created = await createUserPreference(data);
        setPreference(created);
      } else {
        const updated = await replaceUserPreference(data);
        setPreference(updated);
      }
    } catch (error) {
      console.error("Failed to save preference", error);
    }
  }

  async function handleAvatarUpload(file: File) {
    try {
      await uploadMyAvatar(file);
    } catch (error) {
      console.error("Failed to upload avatar", error);
    }
  }

  if (isLoading) {
    return (
      <main className="profile-page">
        <section className="profile-page__loading">
          <Loader />
          <p>Loading your profile...</p>
        </section>
      </main>
    );
  }

  return (
    <main className="profile-page">
      <section className="profile-page__hero">
        <div className="profile-page__hero-text">
          <p className="profile-page__badge">Your personal space</p>
          <h1 className="profile-page__title">My profile</h1>
          <p className="profile-page__description">
            Manage your profile, bio and preferences so MatchMe can recommend
            the right people for your ride.
          </p>
        </div>
      </section>

      <section className="profile-page__content">
        <AvatarUpload onUpload={handleAvatarUpload} />

        <Card>
          {profile ? (
            <ProfileForm profile={profile} onSave={handleProfileSave} />
          ) : (
            <div className="profile-page__empty">
              <p className="profile-page__empty-label">Profile setup</p>
              <h2 className="profile-page__empty-title">Create your profile</h2>
              <p className="profile-page__empty-description">
                Start by creating an empty profile and then fill in your
                details.
              </p>
              <Button
                type="button"
                onClick={() => handleProfileSave({ aboutMe: "" })}
              >
                Initialize empty profile
              </Button>
            </div>
          )}
        </Card>

        <div className="profile-page__section">
          <Card>
            <BioForm bio={bio} cities={cities} onSave={handleBioSave} />
          </Card>
        </div>

        <div className="profile-page__section">
          <Card>
            <PreferenceForm
              preference={preference}
              onSave={handlePreferenceSave}
            />
          </Card>
        </div>
      </section>
    </main>
  );
}