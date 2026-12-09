package com.sti.lostandfound.service.impl;

import com.sti.lostandfound.datastructure.DataStructureManager;
import com.sti.lostandfound.dto.ItemSearchCriteria;
import com.sti.lostandfound.exception.ResourceNotFoundException;
import com.sti.lostandfound.model.ActivityType;
import com.sti.lostandfound.model.Claim;
import com.sti.lostandfound.model.Item;
import com.sti.lostandfound.model.ItemCategory;
import com.sti.lostandfound.model.ItemStatus;
import com.sti.lostandfound.model.User;
import com.sti.lostandfound.repository.ClaimRepository;
import com.sti.lostandfound.repository.ItemRepository;
import com.sti.lostandfound.service.ActivityLogService;
import com.sti.lostandfound.service.ItemService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of ItemService. Holds the business rules for lost and found items.
 * Every change is saved to the database and then copied into the data structures.
 */
@Service
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;
    private final ClaimRepository claimRepository;
    private final ActivityLogService activityLogService;
    private final DataStructureManager dataStructures;

    public ItemServiceImpl(ItemRepository itemRepository, ClaimRepository claimRepository,
                           ActivityLogService activityLogService, DataStructureManager dataStructures) {
        this.itemRepository = itemRepository;
        this.claimRepository = claimRepository;
        this.activityLogService = activityLogService;
        this.dataStructures = dataStructures;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Item> findAll() {
        return itemRepository.findAll(Sort.by(Sort.Direction.DESC, "reportedAt"));
    }

    /** Filters the in-memory ArrayList (kept in sync with the database) using the criteria. */
    @Override
    @Transactional(readOnly = true)
    public List<Item> search(ItemSearchCriteria criteria) {
        ItemSearchCriteria filters = criteria == null
                ? new ItemSearchCriteria(null, null, null, null, null, null)
                : criteria;
        return dataStructures.filterItems(item -> matches(item, filters)).stream()
                .sorted(Comparator.comparing(Item::getReportedAt, Comparator.reverseOrder()))
                .toList();
    }

    /** Looks in the HashMap first. If the item is missing there, it is loaded from the database. */
    @Override
    @Transactional(readOnly = true)
    public Optional<Item> findById(Long itemId) {
        Optional<Item> indexed = dataStructures.findIndexedItem(itemId);
        if (indexed.isPresent()) {
            return indexed;
        }
        Optional<Item> fromDatabase = itemRepository.findById(itemId);
        fromDatabase.ifPresent(dataStructures::indexItem);
        return fromDatabase;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Item> findReportsBy(User reporter) {
        return itemRepository.findByReporterOrderByReportedAtDesc(reporter);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Item> findRecent() {
        return itemRepository.findTop5ByOrderByReportedAtDesc();
    }

    @Override
    @Transactional
    public Item reportItem(ItemStatus reportType, String name, ItemCategory category, String description,
                           LocalDate occurredDate, String location, String identifyingFeatures,
                           String contactInfo, User reporter) {
        // The Item constructor validates every field and allows only LOST or FOUND.
        Item item = new Item(name, category, reportType, description, occurredDate,
                location, identifyingFeatures, contactInfo, reporter);
        Item saved = itemRepository.save(item);
        dataStructures.indexItem(saved);
        activityLogService.log(ActivityType.ITEM_REPORTED,
                "Reported " + (reportType == ItemStatus.LOST ? "lost" : "found") + " item "
                        + saved.getItemCode() + ": " + saved.getName(),
                reporter);
        return saved;
    }

    @Override
    @Transactional
    public Item updateItem(Long itemId, String name, ItemCategory category, String description,
                           LocalDate occurredDate, String location, String identifyingFeatures,
                           String contactInfo, User actor) {
        Item item = getOrThrow(itemId);
        item.setName(name);
        item.setCategory(category);
        item.setDescription(description);
        item.setOccurredDate(occurredDate);
        item.setLocation(location);
        item.setIdentifyingFeatures(identifyingFeatures);
        item.setContactInfo(contactInfo);
        dataStructures.indexItem(item);
        activityLogService.log(ActivityType.ITEM_UPDATED,
                "Updated item " + item.getItemCode() + ": " + item.getName(), actor);
        return item;
    }

    @Override
    @Transactional
    public Item changeStatus(Long itemId, ItemStatus newStatus, User actor) {
        Item item = getOrThrow(itemId);
        ItemStatus oldStatus = item.getStatus();
        // The Item entity rejects invalid moves with InvalidStatusTransitionException.
        item.changeStatus(newStatus);
        dataStructures.indexItem(item);
        activityLogService.log(ActivityType.ITEM_STATUS_CHANGED,
                "Item " + item.getItemCode() + " changed from " + oldStatus + " to " + newStatus, actor);
        return item;
    }

    /**
     * The owner cancels their own LOST report. Anyone else is refused, and only a LOST item can be cancelled.
     */
    @Override
    @Transactional
    public Item cancelReport(Long itemId, User actor) {
        Item item = getOrThrow(itemId);
        if (!item.getReporter().getId().equals(actor.getId())) {
            throw new IllegalStateException("Only the student who reported this item can cancel the report.");
        }
        item.cancelReport();   // LOST -> CLOSED, validated inside the Item entity
        dataStructures.indexItem(item);
        activityLogService.log(ActivityType.ITEM_STATUS_CHANGED,
                "Owner cancelled lost report " + item.getItemCode(), actor);
        return item;
    }

    @Override
    @Transactional
    public void attachImage(Long itemId, String imagePath) {
        Item item = getOrThrow(itemId);
        item.setImagePath(imagePath);
        dataStructures.indexItem(item);
    }

    @Override
    @Transactional
    public void deleteItem(Long itemId, User actor) {
        Item item = getOrThrow(itemId);
        if (claimRepository.existsByItem(item)) {
            throw new IllegalStateException(
                    "This item has claims. Change its status to CLOSED instead.");
        }
        String code = item.getItemCode();
        itemRepository.delete(item);
        dataStructures.removeItem(itemId);
        activityLogService.log(ActivityType.ITEM_DELETED, "Deleted item " + code, actor);
    }

    @Override
    @Transactional
    public int deleteItemHistory(List<Long> itemIds, User admin) {
        List<Long> ids = distinctSelection(itemIds);
        List<Item> items = itemRepository.findAllById(ids);
        if (items.size() != ids.size()) {
            throw new IllegalArgumentException(
                    "Some selected item records no longer exist. Refresh the page and try again.");
        }

        // Claims point to their item, so they are deleted first (otherwise the database refuses).
        List<Long> claimIds = new ArrayList<>();
        for (Item item : items) {
            List<Claim> claims = claimRepository.findByItem(item);
            claims.forEach(claim -> claimIds.add(claim.getId()));
            claimRepository.deleteAll(claims);
        }
        claimRepository.flush();
        itemRepository.deleteAll(items);
        itemRepository.flush();   // any database error happens here, before the data structures change

        // Keep the ArrayList, HashMap and Queue in sync with the database.
        items.forEach(item -> dataStructures.removeItem(item.getId()));
        dataStructures.removeClaimsFromQueue(claimIds);

        activityLogService.log(ActivityType.HISTORY_DELETED,
                "Deleted " + items.size() + " item record(s) from history"
                        + (claimIds.isEmpty() ? "" : " and " + claimIds.size() + " related claim(s)")
                        + ": " + summarize(items.stream().map(Item::getItemCode).toList()),
                admin);
        return items.size();
    }

    @Override
    @Transactional(readOnly = true)
    public long countByStatus(ItemStatus status) {
        return itemRepository.countByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public long countAll() {
        return itemRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public void reloadIndex() {
        itemRepository.findAll().forEach(dataStructures::indexItem);
    }

    // ---------- Private helpers ----------

    /** Removes duplicates and rejects an empty selection. */
    private static List<Long> distinctSelection(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new IllegalArgumentException("Select at least one record to delete.");
        }
        return new ArrayList<>(new LinkedHashSet<>(ids));
    }

    /** "ITM-1, ITM-2, ITM-3 and 4 more" so the log description stays short. */
    private static String summarize(List<String> codes) {
        int shown = Math.min(5, codes.size());
        String text = String.join(", ", codes.subList(0, shown));
        return codes.size() > shown ? text + " and " + (codes.size() - shown) + " more" : text;
    }

    private Item getOrThrow(Long itemId) {
        return itemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found."));
    }

    private boolean matches(Item item, ItemSearchCriteria criteria) {
        if (hasText(criteria.keyword())) {
            String needle = lower(criteria.keyword().trim());
            boolean found = lower(item.getName()).contains(needle)
                    || lower(item.getDescription()).contains(needle)
                    || lower(item.getItemCode()).contains(needle);
            if (!found) {
                return false;
            }
        }
        if (criteria.category() != null && item.getCategory() != criteria.category()) {
            return false;
        }
        if (criteria.status() != null && item.getStatus() != criteria.status()) {
            return false;
        }
        if (criteria.fromDate() != null && item.getOccurredDate().isBefore(criteria.fromDate())) {
            return false;
        }
        if (criteria.toDate() != null && item.getOccurredDate().isAfter(criteria.toDate())) {
            return false;
        }
        if (hasText(criteria.location())) {
            return lower(item.getLocation()).contains(lower(criteria.location().trim()));
        }
        return true;
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static String lower(String value) {
        return value.toLowerCase(Locale.ROOT);
    }
}