package com.agroconnect.rental.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "damage_reports")
public class DamageReportRecord {

    @Id
    private String id;
    private String rentalId;
    private String rentalEquipmentId;
    private String rentalEquipmentName;
    private String severity;
    private String description;
    private List<String> photoUrls = new ArrayList<>();
    private String photoUrl;
    private DamageReportStatus status;
    private LocalDateTime reportedAt;
    private String reportedById;
    private String reportedByName;
    private LocalDateTime resolvedAt;
    private String resolvedById;
    private String resolvedByName;
    private String resolutionNote;

    public DamageReportRecord() {
    }

    public DamageReportRecord(
            String id,
            String rentalId,
            String rentalEquipmentId,
            String rentalEquipmentName,
            String severity,
            String description,
            List<String> photoUrls,
            String photoUrl,
            DamageReportStatus status,
            LocalDateTime reportedAt,
            String reportedById,
            String reportedByName,
            LocalDateTime resolvedAt,
            String resolvedById,
            String resolvedByName,
            String resolutionNote
    ) {
        this.id = id;
        this.rentalId = rentalId;
        this.rentalEquipmentId = rentalEquipmentId;
        this.rentalEquipmentName = rentalEquipmentName;
        this.severity = severity;
        this.description = description;
        this.photoUrls = photoUrls == null ? new ArrayList<>() : photoUrls;
        this.photoUrl = photoUrl;
        this.status = status;
        this.reportedAt = reportedAt;
        this.reportedById = reportedById;
        this.reportedByName = reportedByName;
        this.resolvedAt = resolvedAt;
        this.resolvedById = resolvedById;
        this.resolvedByName = resolvedByName;
        this.resolutionNote = resolutionNote;
    }

    public static DamageReportRecord create(
            String rentalId,
            String rentalEquipmentId,
            String rentalEquipmentName,
            String severity,
            String description,
            String photoUrl,
            List<String> photoUrls,
            String reportedById,
            String reportedByName
    ) {
        List<String> normalizedPhotos = photoUrls == null ? new ArrayList<>() : new ArrayList<>(photoUrls);
        String primaryPhoto = normalizePhotoUrl(photoUrl, normalizedPhotos);
        DamageReportRecord record = new DamageReportRecord();
        record.setId("damage-" + UUID.randomUUID());
        record.setRentalId(rentalId);
        record.setRentalEquipmentId(rentalEquipmentId);
        record.setRentalEquipmentName(rentalEquipmentName);
        record.setSeverity(severity);
        record.setDescription(description);
        record.setPhotoUrls(normalizedPhotos);
        record.setPhotoUrl(primaryPhoto);
        record.setStatus(DamageReportStatus.OPEN);
        record.setReportedAt(LocalDateTime.now());
        record.setReportedById(reportedById);
        record.setReportedByName(reportedByName);
        return record;
    }

    public void markResolved(String resolutionNote, String resolvedById, String resolvedByName) {
        this.status = DamageReportStatus.RESOLVED;
        this.resolutionNote = resolutionNote;
        this.resolvedById = resolvedById;
        this.resolvedByName = resolvedByName;
        this.resolvedAt = LocalDateTime.now();
    }

    private static String normalizePhotoUrl(String photoUrl, List<String> photoUrls) {
        if (photoUrl != null && !photoUrl.isBlank()) {
            return photoUrl.trim();
        }
        if (photoUrls == null || photoUrls.isEmpty()) {
            return null;
        }
        String first = photoUrls.get(0);
        return first == null || first.isBlank() ? null : first.trim();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRentalId() {
        return rentalId;
    }

    public void setRentalId(String rentalId) {
        this.rentalId = rentalId;
    }

    public String getRentalEquipmentId() {
        return rentalEquipmentId;
    }

    public void setRentalEquipmentId(String rentalEquipmentId) {
        this.rentalEquipmentId = rentalEquipmentId;
    }

    public String getRentalEquipmentName() {
        return rentalEquipmentName;
    }

    public void setRentalEquipmentName(String rentalEquipmentName) {
        this.rentalEquipmentName = rentalEquipmentName;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getPhotoUrls() {
        return photoUrls;
    }

    public void setPhotoUrls(List<String> photoUrls) {
        this.photoUrls = photoUrls == null ? new ArrayList<>() : photoUrls;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public DamageReportStatus getStatus() {
        return status;
    }

    public void setStatus(DamageReportStatus status) {
        this.status = status;
    }

    public LocalDateTime getReportedAt() {
        return reportedAt;
    }

    public void setReportedAt(LocalDateTime reportedAt) {
        this.reportedAt = reportedAt;
    }

    public String getReportedById() {
        return reportedById;
    }

    public void setReportedById(String reportedById) {
        this.reportedById = reportedById;
    }

    public String getReportedByName() {
        return reportedByName;
    }

    public void setReportedByName(String reportedByName) {
        this.reportedByName = reportedByName;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public String getResolvedById() {
        return resolvedById;
    }

    public void setResolvedById(String resolvedById) {
        this.resolvedById = resolvedById;
    }

    public String getResolvedByName() {
        return resolvedByName;
    }

    public void setResolvedByName(String resolvedByName) {
        this.resolvedByName = resolvedByName;
    }

    public String getResolutionNote() {
        return resolutionNote;
    }

    public void setResolutionNote(String resolutionNote) {
        this.resolutionNote = resolutionNote;
    }
}
