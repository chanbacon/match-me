export async function getMyProfile() {
  return {
    name: "Getter",
    aboutMe: "I like traveling and meeting new people",
    city: "Tallinn",
    profilePictureUrl: "",

    gender: "female",
    interests: "music, hiking",
    musicGenre: "rock",
    talkativeLevel: "4",
    travelPattern: "weekend trips",

    preferredGender: "any",
    preferredRoles: "friends",
    radius: "50"
  };
}

export async function updateMyProfile(data: any) {
  console.log("Saving profile", data);

  return data;
}