package com.sti.lostandfound.model;

import com.sti.lostandfound.exception.InvalidStatusTransitionException;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * A lost or found item report.
 * ENCAPSULATION: fields are private, and every change goes through a validated method.
 */
@Entity
@Table(name = "items")
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Unique, human-readable ID such as ITM-1A2B3C4D. */
    @Column(nullable = false, unique = true, length = 20)
    private String itemCode;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ItemCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ItemStatus status;

    @Column(nullable = false, length = 1000)
    private String description;

    /** Date the item was lost or found. */
    @Column(nullable = false)
    private LocalDate occurredDate;

    @Column(nullable = false, length = 150)
    private String location;

    @Column(length = 500)
    private String identifyingFeatures;

    @Column(nullable = false, length = 150)
    private String contactInfo;

    /** Relative path of the optional uploaded image. */
    @Column(length = 255)
    private String imagePath;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "reporter_id", nullable = false)
    private User reporter;

    @Column(nullable = false, updatable = false)
    private LocalDateTime reportedAt = LocalDateTime.now();

    /** Required by JPA. */
    protected Item() {
    }

    /**
     * Creates a new report. The initial status must be LOST or FOUND.
     */
    public Item(String name, ItemCategory category, ItemStatus initialStatus, String description,
                LocalDate occurredDate, String location, String identifyingFeatures,
                String contactInfo, User reporter) {
        this.itemCode = generateItemCode();
        setName(name);
        setCategory(category);
        setInitialStatus(initialStatus);
        setDescription(description);
        setOccurredDate(occurredDate);
        setLocation(location);
        setIdentifyingFeatures(identifyingFeatures);
        setContactInfo(contactInfo);
        setReporter(reporter);
    }

    private static String generateItemCode() {
        return "ITM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    // ---------- Getters ----------

    public Long getId() {
        return id;
    }

    public String getItemCode() {
        return itemCode;
    }

    public String getName() {
        return name;
    }

    public ItemCategory getCategory() {
        return category;
    }

    public ItemStatus getStatus() {
        return status;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getOccurredDate() {
        return occurredDate;
    }

    public String getLocation() {
        return location;
    }

    public String getIdentifyingFeatures() {
        return identifyingFeatures;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public String getImagePath() {
        return imagePath;
    }

    public User getReporter() {
        return reporter;
    }

    public LocalDateTime getReportedAt() {
        return reportedAt;
    }

    // ---------- Validated setters ----------

    public void setName(String name) {
        this.name = FieldValidator.requireText(name, "Item name", 100);
    }

    public void setCategory(ItemCategory category) {
        if (category == null) {
            throw new IllegalArgumentException("Item category is required.");
        }
        this.category = category;
    }

    private void setInitialStatus(ItemStatus initialStatus) {
        if (initialStatus != ItemStatus.LOST && initialStatus != ItemStatus.FOUND) {
            throw new IllegalArgumentException("A new report must be LOST or FOUND.");
        }
        this.status = initialStatus;
    }

    public void setDescription(String description) {
        this.description = FieldValidator.requireText(description, "Description", 1000);
    }

    public void setOccurredDate(LocalDate occurredDate) {
        this.occurredDate = FieldValidator.requireNotFutureDate(occurredDate, "Date");
    }

    public void setLocation(String location) {
        this.location = FieldValidator.requireText(location, "Location", 150);
    }

    public void setIdentifyingFeatures(String identifyingFeatures) {
        this.identifyingFeatures = FieldValidator.optionalText(
                identifyingFeatures, "Identifying characteristics", 500);
    }

    public void setContactInfo(String contactInfo) {
        this.contactInfo = FieldValidator.requireText(contactInfo, "Contact information", 150);
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    private void setReporter(User reporter) {
        if (reporter == null) {
            throw new IllegalArgumentException("Reporter is required.");
        }
        this.reporter = reporter;
    }

    // ---------- Business rules ----------

    /**
     * Moves the item to a new status if the transition is allowed.
     * Invalid moves throw InvalidStatusTransitionException instead of failing silently.
     */
    public void changeStatus(ItemStatus next) {
        if (next == null) {
            throw new IllegalArgumentException("Status is required.");
        }
        if (!status.canTransitionTo(next)) {
            throw new InvalidStatusTransitionException(
                    "An item cannot move from " + status + " to " + next + ".");
        }
        this.status = next;
    }

    /** Only a FOUND item can be claimed. A LOST item is the owner's own report, so no one claims it. */
    public boolean isClaimable() {
        return status == ItemStatus.FOUND;
    }

    /** The owner cancels their own LOST report, for example after finding the item themselves. */
    public void cancelReport() {
        if (status != ItemStatus.LOST) {
            throw new InvalidStatusTransitionException("Only a lost report can be cancelled.");
        }
        this.status = ItemStatus.CLOSED;
    }
}