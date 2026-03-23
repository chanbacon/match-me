package kood.matchme.backend.feature.profile.dto.v1;

import lombok.*;

/**
 * DTO for PATCH requests
 */
@Data
public class ProfileUpdate {
  private String aboutMe;
}