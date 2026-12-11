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
 * WHAT THIS FILE DOES:
 * The MODEL (blueprint) for one reported item, either LOST or FOUND.
 * Each row in the "items" table becomes one Item object.
 * The pages show it as a "claim ticket" card with a ticket number.
 *
 * DITO PUMAPASOK: OOP - Encapsulation (private fields, validated setters),
 * Abstraction (status rules are asked from ItemStatus), and the Entity/JPA
 * relationship (many Items belong to one User).
 */
@Entity                       // JPA: this class is saved in the database
@Table(name = "items")        // the table name in the database
public class Item {

    // Primary key. The database gives each item a number automatically.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The code shown on the card, for example LF-3FA92C1B. unique = no two items share it.
    @Column(nullable = false, unique = true, length = 20)
    private String ticketNumber;

    @Column(nullable = false, length = 100)
    private String name;

    // Saved as text, for example "BAG", so the database is easy to read.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ItemCategory category;

    // Current status: LOST, FOUND, CLAIMED, RETURNED, or CLOSED.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ItemStatus status;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(nullable = false, length = 150)
    private String location;

    // The date the item was lost or found (not the date it was typed in).
    @Column(nullable = false)
    private LocalDate occurredDate;

    @Column(nullable = false, length = 150)
    private String contactInfo;

    // Optional extra details, for example "scratch on the lid".
    @Column(length = 500)
    private String identifyingFeatures;

    // File name of the uploaded photo. Null if there is no photo.
    @Column(length = 255)
    private String imagePath;

    // Where a FOUND item is kept now, so the owner knows where to pick it up.
    @Column(length = 150)
    private String custodyLocation;

    // The user who reported the item. One User can have many Items (a relationship).
    @ManyToOne(optional = false)
    private User reporter;

    // The owner's secret mark, HASHED with PasswordEncoder. Never stored or shown in plain text.
    @Column(length = 100)
    private String secretMarkHash;

    // What kind of report this is: LOST or FOUND. Kept apart from status, so the tags stay correct.
    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private ReportType reportType;

    // For a FOUND report made from a LOST item: the LOST report it matches. Null otherwise.
    @ManyToOne
    private Item matchedLost;

    // The exact date and time the report was saved.
    @Column(nullable = false)
    private LocalDateTime reportedAt;

    /** No-argument constructor required by JPA. JPA uses it to load rows from the database. */
    protected Item() {
    }

    /**
     * Creates a NEW report. Used when a student submits the Report form.
     * The ticket number and the report time are created here automatically.
     */
    public Item(String name, ItemCategory category, ItemStatus status, String description,
                String location, LocalDate occurredDate, String contactInfo, User reporter) {
        // Each setter checks its own input and throws an error if the input is wrong.
        setName(name);
        setCategory(category);
        // A new report can only start as LOST or FOUND. Anything else is rejected.
        if (status != ItemStatus.LOST && status != ItemStatus.FOUND) {
            throw new IllegalArgumentException("A new report must be LOST or FOUND.");
        }
        this.status = status;
        this.reportType = status == ItemStatus.LOST ? ReportType.LOST : ReportType.FOUND;
        setDescription(description);
        setLocation(location);
        setOccurredDate(occurredDate);
        setContactInfo(contactInfo);
        // Every report must have a reporter.
        if (reporter == null) {
            throw new IllegalArgumentException("A report must have a reporter.");
        }
        this.reporter = reporter;
        // Random ticket number: "LF-" + the first 8 characters of a random UUID, in capitals.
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
        // trim() removes extra spaces at the start and end before saving.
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

    // OOP CONCEPT: ENCAPSULATION
    // WHERE: Item.java, the private field "status" and the method changeStatus()
    // CONNECTION: ClaimServiceImpl.approveClaim() calls item.changeStatus(ItemStatus.CLAIMED).
    // EXPLANATION: I used a private status field to protect the item's information. Nobody
    // can set it directly, so changeStatus() checks with ItemStatus.canTransitionTo() first.
    /**
     * Moves the item to a new status, but only if ItemStatus allows it.
     * Throws InvalidStatusTransitionException if the move is not allowed.
     * This is the main "rule guard" for status changes.
     */
    public void changeStatus(ItemStatus next) {
        // Ask the current status whether it may move to the next status (see ItemStatus).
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

    /** Sets the date the item was lost or found. The date cannot be in the future. */
    public void setOccurredDate(LocalDate occurredDate) {
        if (occurredDate == null) {
            throw new IllegalArgumentException("Date is required.");
        }
        // isAfter(today) means the date is in the future, which is not allowed.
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
        // ?: means: if the text is empty, save null; otherwise save the trimmed text.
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
     * Used by the Claim constructor and by the Item Details page.
     */
    public boolean isClaimable() {
        return status == ItemStatus.FOUND;
    }

    /**
     * Returns true if the given user is the one who reported this item.
     * Used to stop people from claiming their own item.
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
     * Sets where the found item is kept now. Required for FOUND items.
     * The status must already be set before this is called.
     */
    public void setCustodyLocation(String custodyLocation) {
        boolean blank = custodyLocation == null || custodyLocation.isBlank();
        // A FOUND item must say where it is kept. A LOST item may leave it empty.
        if (status == ItemStatus.FOUND && blank) {
            throw new IllegalArgumentException("Please say where the item is now.");
        }
        if (!blank && custodyLocation.trim().length() > 150) {
            throw new IllegalArgumentException("Where the item is now must be 150 characters or fewer.");
        }
        this.custodyLocation = blank ? null : custodyLocation.trim();
    }

    /** Returns the hashed secret mark, or null. Never show this value on a web page. */
    public String getSecretMarkHash() {
        return secretMarkHash;
    }

    /** Stores the already-hashed secret mark. The service does the hashing, not this class. */
    public void setSecretMarkHash(String secretMarkHash) {
        this.secretMarkHash = secretMarkHash;
    }

    /** Returns true if this item has a secret mark. Used by the claim form. */
    public boolean hasSecretMark() {
        return secretMarkHash != null;
    }

    /** Returns LOST or FOUND. Rows saved before this field existed fall back to their status. */
    public ReportType getReportType() {
        if (reportType != null) {
            return reportType;
        }
        return (status == ItemStatus.LOST || status == ItemStatus.CLOSED) ? ReportType.LOST : ReportType.FOUND;
    }

    /** Returns true if this is a LOST report. */
    public boolean isLostReport() {
        return getReportType() == ReportType.LOST;
    }

    /** Returns the LOST report this FOUND report matches, or null if it is not linked. */
    public Item getMatchedLost() {
        return matchedLost;
    }

    /** Connects this FOUND report to the LOST report it matches. */
    public void setMatchedLost(Item matchedLost) {
        this.matchedLost = matchedLost;
    }
}
