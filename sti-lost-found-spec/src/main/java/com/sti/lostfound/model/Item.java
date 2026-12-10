package com.sti.lostfound.model;

import com.sti.lostfound.exception.InvalidStatusTransitionException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * One reported item, either LOST (the owner reported it missing) or FOUND (someone turned it in).
 * It is shown on the pages as a "claim ticket" card with its ticket number.
 * Encapsulation: every field is private, and setters check the input before saving it.
 * Status changes go through changeStatus(), which uses the ItemStatus rules.
 */
@Entity
@Table(name = "items")
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The ticket number is the code shown on the card, for example LF-3FA92C1B.
    @Column(nullable = false, unique = true, length = 20)
    private String ticketNumber;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ItemCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ItemStatus status;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(nullable = false, length = 150)
    private String location;

    @Column(nullable = false)
    private LocalDate occurredDate;

    @Column(nullable = false, length = 150)
    private String contactInfo;

    @Column(length = 500)
    private String identifyingFeatures;

    @Column(length = 255)
    private String imagePath;

    // Where a FOUND item is kept now, so the owner knows where to pick it up.
    @Column(length = 150)
    private String custodyLocation;

    // The user who reported the item. Many items can belong to one user.
    @ManyToOne(optional = false)
    private User reporter;

    @Column(nullable = false)
    private LocalDateTime reportedAt;

    /** No-argument constructor required by JPA. */
    protected Item() {
    }

    /**
     * Creates a new report. Inputs:
     * name, category, status (must be LOST or FOUND), description, location,
     * the date it was lost or found, the contact info, and the reporter.
     * The ticket number and the report time are created here automatically.
     */
    public Item(String name, ItemCategory category, ItemStatus status, String description,
                String location, LocalDate occurredDate, String contactInfo, User reporter) {
        setName(name);
        setCategory(category);
        if (status != ItemStatus.LOST && status != ItemStatus.FOUND) {
            throw new IllegalArgumentException("A new report must be LOST or FOUND.");
        }
        this.status = status;
        setDescription(description);
        setLocation(location);
        setOccurredDate(occurredDate);
        setContactInfo(contactInfo);
        if (reporter == null) {
            throw new IllegalArgumentException("A report must have a reporter.");
        }
        this.reporter = reporter;
        this.ticketNumber = "LF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.reportedAt = LocalDateTime.now();
    }

    /** Returns the database id, or null if the item has not been saved yet. */
    public Long getId() {
        return id;
    }

    /** Returns the ticket number, for example LF-3FA92C1B. */
    public String getTicketNumber() {
        return ticketNumber;
    }

    /** Returns the item name. */
    public String getName() {
        return name;
    }

    /** Sets the item name. Input must not be blank and at most 100 characters. */
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Item name is required.");
        }
        if (name.trim().length() > 100) {
            throw new IllegalArgumentException("Item name must be 100 characters or fewer.");
        }
        this.name = name.trim();
    }

    /** Returns the category. */
    public ItemCategory getCategory() {
        return category;
    }

    /** Sets the category. Input must be chosen (not null). */
    public void setCategory(ItemCategory category) {
        if (category == null) {
            throw new IllegalArgumentException("Please choose a category.");
        }
        this.category = category;
    }

    /** Returns the current status. */
    public ItemStatus getStatus() {
        return status;
    }

    /**
     * Moves the item to a new status, but only if ItemStatus allows it.
     * Input: the new status. Throws InvalidStatusTransitionException if the move is not allowed.
     */
    public void changeStatus(ItemStatus next) {
        if (!status.canTransitionTo(next)) {
            throw new InvalidStatusTransitionException(
                    "A " + status + " item cannot be changed to " + next + ".");
        }
        this.status = next;
    }

    /** Returns the description. */
    public String getDescription() {
        return description;
    }

    /** Sets the description. Input must not be blank and at most 500 characters. */
    public void setDescription(String description) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Description is required.");
        }
        if (description.trim().length() > 500) {
            throw new IllegalArgumentException("Description must be 500 characters or fewer.");
        }
        this.description = description.trim();
    }

    /** Returns the location. */
    public String getLocation() {
        return location;
    }

    /** Sets the location. Input must not be blank and at most 150 characters. */
    public void setLocation(String location) {
        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("Location is required.");
        }
        if (location.trim().length() > 150) {
            throw new IllegalArgumentException("Location must be 150 characters or fewer.");
        }
        this.location = location.trim();
    }

    /** Returns the date the item was lost or found. */
    public LocalDate getOccurredDate() {
        return occurredDate;
    }

    /**
     * Sets the date the item was lost or found. The date cannot be in the future.
     */
    public void setOccurredDate(LocalDate occurredDate) {
        if (occurredDate == null) {
            throw new IllegalArgumentException("Date is required.");
        }
        if (occurredDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("The date cannot be in the future.");
        }
        this.occurredDate = occurredDate;
    }

    /** Returns the contact information. */
    public String getContactInfo() {
        return contactInfo;
    }

    /** Sets the contact information. Input must not be blank and at most 150 characters. */
    public void setContactInfo(String contactInfo) {
        if (contactInfo == null || contactInfo.isBlank()) {
            throw new IllegalArgumentException("Contact information is required.");
        }
        if (contactInfo.trim().length() > 150) {
            throw new IllegalArgumentException("Contact information must be 150 characters or fewer.");
        }
        this.contactInfo = contactInfo.trim();
    }

    /** Returns the identifying features, or null if none were given. */
    public String getIdentifyingFeatures() {
        return identifyingFeatures;
    }

    /** Sets the identifying features. This field is optional; blank becomes null. */
    public void setIdentifyingFeatures(String identifyingFeatures) {
        if (identifyingFeatures != null && identifyingFeatures.trim().length() > 500) {
            throw new IllegalArgumentException("Identifying features must be 500 characters or fewer.");
        }
        this.identifyingFeatures = (identifyingFeatures == null || identifyingFeatures.isBlank())
                ? null
                : identifyingFeatures.trim();
    }

    /** Returns the saved photo file name, or null if there is no photo. */
    public String getImagePath() {
        return imagePath;
    }

    /** Sets the saved photo file name. Input is the name the file storage gave the photo. */
    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    /** Returns the user who reported this item. */
    public User getReporter() {
        return reporter;
    }

    /** Returns the time the item was reported. */
    public LocalDateTime getReportedAt() {
        return reportedAt;
    }

    /**
     * Returns true if this item can be claimed. Only FOUND items can be claimed.
     * A LOST item is the owner's own report, so nobody claims it.
     */
    public boolean isClaimable() {
        return status == ItemStatus.FOUND;
    }

    /**
     * Returns true if the given user is the one who reported this item.
     * Input: any user. Result: true only when the ids match.
     */
    public boolean isReportedBy(User user) {
        return user != null && reporter.getId() != null && reporter.getId().equals(user.getId());
    }

    /**
     * Puts the status back to an earlier value. ONLY the Undo feature uses this, to reverse
     * the last admin action. Normal status changes must go through changeStatus().
     */
    public void restoreStatus(ItemStatus previous) {
        this.status = previous;
    }

    /** Returns where the found item is kept now (for FOUND items), or null. */
    public String getCustodyLocation() {
        return custodyLocation;
    }

    /**
     * Sets where the found item is kept now, so the owner knows where to get it.
     * Required for FOUND items. Input must be at most 150 characters.
     */
    public void setCustodyLocation(String custodyLocation) {
        boolean blank = custodyLocation == null || custodyLocation.isBlank();
        if (status == ItemStatus.FOUND && blank) {
            throw new IllegalArgumentException("Please say where the item is now.");
        }
        if (!blank && custodyLocation.trim().length() > 150) {
            throw new IllegalArgumentException("Where the item is now must be 150 characters or fewer.");
        }
        this.custodyLocation = blank ? null : custodyLocation.trim();
    }
}
