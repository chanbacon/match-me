package kood.matchme.backend.infrastructure.web.resource.connection;

public record ConnectionResponse(
    String id,
    String initiatorId,
    String receiverId,
    String status,
    String initiatedAt,
    String acceptedAt,
    String rejectedAt) {
}
