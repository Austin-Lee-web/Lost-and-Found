package com.sti.lostandfound.dto;

import com.sti.lostandfound.model.ItemCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

/**
 * Form data for reporting or editing an item. Bean Validation checks the
 * format here; the service layer checks the business rules.
 */
public class ItemForm {

    @NotBlank(message = "Item name is required.")
    @Size(max = 100, message = "Item name must be 100 characters or fewer.")
    private String name;

    @NotNull(message = "Choose a category.")
    private ItemCategory category;

    @NotBlank(message = "Description is required.")
    @Size(max = 1000, message = "Description must be 1000 characters or fewer.")
    private String description;

    @NotNull(message = "Choose a date.")
    @PastOrPresent(message = "The date cannot be in the future.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate occurredDate;

    @NotBlank(message = "Location is required.")
    @Size(max = 150, message = "Location must be 150 characters or fewer.")
    private String location;

    @Size(max = 500, message = "Identifying characteristics must be 500 characters or fewer.")
    private String identifyingFeatures;

    @NotBlank(message = "Contact information is required.")
    @Size(max = 150, message = "Contact information must be 150 characters or fewer.")
    private String contactInfo;

    private MultipartFile imageFile;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public ItemCategory getCategory() { return category; }
    public void setCategory(ItemCategory category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDate getOccurredDate() { return occurredDate; }
    public void setOccurredDate(LocalDate occurredDate) { this.occurredDate = occurredDate; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getIdentifyingFeatures() { return identifyingFeatures; }
    public void setIdentifyingFeatures(String identifyingFeatures) { this.identifyingFeatures = identifyingFeatures; }

    public String getContactInfo() { return contactInfo; }
    public void setContactInfo(String contactInfo) { this.contactInfo = contactInfo; }

    public MultipartFile getImageFile() { return imageFile; }
    public void setImageFile(MultipartFile imageFile) { this.imageFile = imageFile; }
}
