package com.sti.lostfound.dto;

import com.sti.lostfound.model.ItemCategory;
import com.sti.lostfound.model.ItemStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

/**
 * The data typed in the Report an Item form (both Lost and Found).
 * Bean Validation checks the required fields and shows the message next to each field.
 * The Item class checks the same rules again, so the data is safe even if the form is bypassed.
 */
public class ItemForm {

    @NotNull(message = "Choose Lost or Found.")
    private ItemStatus type;

    @NotBlank(message = "Item name is required.")
    @Size(max = 100, message = "Item name must be 100 characters or fewer.")
    private String name;

    @NotNull(message = "Please choose a category.")
    private ItemCategory category;

    @NotNull(message = "Please choose the date.")
    @PastOrPresent(message = "The date cannot be in the future.")
    private LocalDate occurredDate;

    @NotBlank(message = "Location is required.")
    @Size(max = 150, message = "Location must be 150 characters or fewer.")
    private String location;

    @NotBlank(message = "Description is required.")
    @Size(max = 500, message = "Description must be 500 characters or fewer.")
    private String description;

    @Size(max = 500, message = "Identifying characteristics must be 500 characters or fewer.")
    private String identifyingFeatures;

    @NotBlank(message = "Contact information is required.")
    @Size(max = 150, message = "Contact information must be 150 characters or fewer.")
    private String contactInfo;

    @Size(max = 150, message = "Where the item is now must be 150 characters or fewer.")
    private String custodyLocation;

    @Size(max = 100, message = "The secret mark must be 100 characters or fewer.")
    private String secretMark;

    // Set only when a finder clicks "I Found This Item": the LOST report this matches.
    private Long lostItemId;

    private MultipartFile photo;

    /** Returns LOST or FOUND. */
    public ItemStatus getType() { return type; }
    /** Sets LOST or FOUND. */
    public void setType(ItemStatus type) { this.type = type; }
    /** Returns the item name. */
    public String getName() { return name; }
    /** Sets the item name. */
    public void setName(String name) { this.name = name; }
    /** Returns the category. */
    public ItemCategory getCategory() { return category; }
    /** Sets the category. */
    public void setCategory(ItemCategory category) { this.category = category; }
    /** Returns the date lost or found. */
    public LocalDate getOccurredDate() { return occurredDate; }
    /** Sets the date lost or found. */
    public void setOccurredDate(LocalDate occurredDate) { this.occurredDate = occurredDate; }
    /** Returns the location. */
    public String getLocation() { return location; }
    /** Sets the location. */
    public void setLocation(String location) { this.location = location; }
    /** Returns the description. */
    public String getDescription() { return description; }
    /** Sets the description. */
    public void setDescription(String description) { this.description = description; }
    /** Returns the identifying characteristics. */
    public String getIdentifyingFeatures() { return identifyingFeatures; }
    /** Sets the identifying characteristics. */
    public void setIdentifyingFeatures(String identifyingFeatures) { this.identifyingFeatures = identifyingFeatures; }
    /** Returns the contact information. */
    public String getContactInfo() { return contactInfo; }
    /** Sets the contact information. */
    public void setContactInfo(String contactInfo) { this.contactInfo = contactInfo; }
    /** Returns where a found item is kept now. */
    public String getCustodyLocation() { return custodyLocation; }
    /** Sets where a found item is kept now. */
    public void setCustodyLocation(String custodyLocation) { this.custodyLocation = custodyLocation; }
    /** Returns the secret mark typed by the finder (not stored in plain text). */
    public String getSecretMark() { return secretMark; }
    /** Sets the secret mark typed by the finder. */
    public void setSecretMark(String secretMark) { this.secretMark = secretMark; }
    /** Returns the uploaded photo, or null. */
    public MultipartFile getPhoto() { return photo; }
    /** Sets the uploaded photo. */
    public void setPhoto(MultipartFile photo) { this.photo = photo; }
    /** Returns the id of the LOST report this found report matches, or null. */
    public Long getLostItemId() { return lostItemId; }
    /** Sets the id of the LOST report this found report matches. */
    public void setLostItemId(Long lostItemId) { this.lostItemId = lostItemId; }
}
