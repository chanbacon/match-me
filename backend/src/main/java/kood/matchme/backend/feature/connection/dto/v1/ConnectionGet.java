package kood.matchme.backend.feature.connection.dto.v1;

import lombok.*;

@Data
public class ConnectionGet {
  String id;
  String initiatorId;
  String receiverId;
  String status;
  String initiatedAt;
  String acceptedAt;
  String removedAt;
}
