package kood.matchme.backend.feature.preference.dto.v1;

import lombok.*;

@Data
public class PreferenceGet {
  String id;
  String gender;
  String role;
  Integer radius;
  String travelPattern;
  String musicGenre;
  Integer talkativeLevel;
}
