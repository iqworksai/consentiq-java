// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The data of a dsr.* webhook. subject and details carry personal data only for an endpoint whose Admin turned it on.
 * @param daysOpen On dsr.overdue.
 * @param details The request details as submitted, with personal data on.
 * @param dueDays On dsr.overdue.
 * @param previousAssigneeId On dsr.assigned.
 * @param previousStatus On dsr.status_changed.
 * @param requestId The reference the person was given.
 * @param subjectRelationship Not sent on dsr.overdue.
 * @param subjectType Not sent on dsr.overdue.
 * @param updatedAt Not sent on dsr.overdue.
 * @param additionalProperties Fields the spec does not name, kept as received.
 */
public record DsrWebhookData(
        String assigneeId,
        String country,
        Long daysOpen,
        String details,
        String dsrId,
        Long dueDays,
        String previousAssigneeId,
        String previousStatus,
        DsrWebhookRegulation regulation,
        String requestId,
        String requestType,
        String status,
        DsrWebhookSubject subject,
        String subjectEmailHash,
        String subjectRelationship,
        String subjectType,
        String submittedAt,
        String updatedAt,
        Map<String, Object> additionalProperties) {
    /** The keys this object always has, by their wire names. A required key may still hold null where the field is nullable. */
    public static final List<String> REQUIRED_FIELDS = List.of("assignee_id", "country", "dsr_id", "regulation", "request_id", "request_type", "status", "subject", "subject_email_hash", "submitted_at");
    /** The required keys that are never null, by their wire names: the required fields the spec does not make nullable. */
    public static final List<String> NON_NULL_FIELDS = List.of("dsr_id", "request_type");

    /** Reads a decoded JSON object; returns null for null. */
    public static DsrWebhookData fromMap(Map<String, ?> map) {
        if (map == null) return null;
        return new DsrWebhookData(
                Wire.str(map.get("assignee_id"), "DsrWebhookData.assignee_id"),
                Wire.str(map.get("country"), "DsrWebhookData.country"),
                Wire.integer(map.get("days_open"), "DsrWebhookData.days_open"),
                Wire.str(map.get("details"), "DsrWebhookData.details"),
                Wire.str(map.get("dsr_id"), "DsrWebhookData.dsr_id"),
                Wire.integer(map.get("due_days"), "DsrWebhookData.due_days"),
                Wire.str(map.get("previous_assignee_id"), "DsrWebhookData.previous_assignee_id"),
                Wire.str(map.get("previous_status"), "DsrWebhookData.previous_status"),
                DsrWebhookRegulation.fromMap(Wire.obj(map.get("regulation"), "DsrWebhookData.regulation")),
                Wire.str(map.get("request_id"), "DsrWebhookData.request_id"),
                Wire.str(map.get("request_type"), "DsrWebhookData.request_type"),
                Wire.str(map.get("status"), "DsrWebhookData.status"),
                DsrWebhookSubject.fromMap(Wire.obj(map.get("subject"), "DsrWebhookData.subject")),
                Wire.str(map.get("subject_email_hash"), "DsrWebhookData.subject_email_hash"),
                Wire.str(map.get("subject_relationship"), "DsrWebhookData.subject_relationship"),
                Wire.str(map.get("subject_type"), "DsrWebhookData.subject_type"),
                Wire.str(map.get("submitted_at"), "DsrWebhookData.submitted_at"),
                Wire.str(map.get("updated_at"), "DsrWebhookData.updated_at"),
                Wire.except(map, java.util.Set.of("assignee_id", "country", "days_open", "details", "dsr_id", "due_days", "previous_assignee_id", "previous_status", "regulation", "request_id", "request_type", "status", "subject", "subject_email_hash", "subject_relationship", "subject_type", "submitted_at", "updated_at")));
    }

    /** The JSON object to send: a required field always, as null when unset; an optional one only when set. */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("assignee_id", assigneeId);
        map.put("country", country);
        Wire.put(map, "days_open", daysOpen);
        Wire.put(map, "details", details);
        map.put("dsr_id", dsrId);
        Wire.put(map, "due_days", dueDays);
        Wire.put(map, "previous_assignee_id", previousAssigneeId);
        Wire.put(map, "previous_status", previousStatus);
        map.put("regulation", regulation == null ? null : regulation.toMap());
        map.put("request_id", requestId);
        map.put("request_type", requestType);
        map.put("status", status);
        map.put("subject", subject == null ? null : subject.toMap());
        map.put("subject_email_hash", subjectEmailHash);
        Wire.put(map, "subject_relationship", subjectRelationship);
        Wire.put(map, "subject_type", subjectType);
        map.put("submitted_at", submittedAt);
        Wire.put(map, "updated_at", updatedAt);
        if (additionalProperties != null) additionalProperties.forEach(map::putIfAbsent);
        return map;
    }
}
