
package com.campus.lostfound.service;

import com.campus.lostfound.dto.ItemRequestDTO;
import com.campus.lostfound.dto.ItemResponseDTO;
import com.campus.lostfound.entity.Item;
import com.campus.lostfound.entity.User;
import com.campus.lostfound.repository.ItemRepository;
import com.campus.lostfound.repository.ClaimRepository;

import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ItemService {

    private final ItemRepository itemRepository;
    private final UserService userService;
    private final ClaimRepository claimRepository;

    public ItemService(
            ItemRepository itemRepository,
            UserService userService,
            ClaimRepository claimRepository) {

        this.itemRepository = itemRepository;
        this.userService = userService;
        this.claimRepository = claimRepository;
    }

    private ItemResponseDTO convertToDTO(Item item) {
        return new ItemResponseDTO(item);
    }

    private List<ItemResponseDTO> convertToDTOList(List<Item> items) {

        List<ItemResponseDTO> responseList = new ArrayList<>();

        for (Item item : items) {
            responseList.add(convertToDTO(item));
        }

        return responseList;
    }

    // Create item
    @Transactional
    public ItemResponseDTO createItem(
            ItemRequestDTO requestDTO,
            String email) {

        User user = userService.getUserByEmail(email);

        Item item = new Item();

        item.setItemName(requestDTO.getItemName());
        item.setDescription(requestDTO.getDescription());
        item.setCategory(requestDTO.getCategory());
        item.setLocation(requestDTO.getLocation());
        item.setStatus(requestDTO.getStatus());
        item.setImageUrl(requestDTO.getImageUrl());
        item.setReportedBy(user);

        Item savedItem = itemRepository.save(item);

        return convertToDTO(savedItem);
    }

    // Get only active LOST and FOUND items
    public List<ItemResponseDTO> getAllItemsAsDTO() {

        List<Item> items = itemRepository.findByStatusIn(
                List.of("LOST", "FOUND")
        );

        return convertToDTOList(items);
    }

    // Get only returned items
    public List<ItemResponseDTO> getReturnedItemsAsDTO() {

        return convertToDTOList(
                itemRepository.findByStatusIgnoreCase("RETURNED")
        );
    }

    // Get item by ID
    public ItemResponseDTO getItemByIdAsDTO(Long id) {

        Item item = itemRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Item not found with ID: " + id
                        ));

        return convertToDTO(item);
    }

    // Update item with ownership verification
    @Transactional
    public ItemResponseDTO updateItem(
            Long id,
            ItemRequestDTO requestDTO,
            String email) {

        User user = userService.getUserByEmail(email);

        Item existingItem = itemRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Item not found"
                        ));

        if (existingItem.getReportedBy() == null ||
                !existingItem.getReportedBy().getId().equals(user.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to update this item"
            );
        }

        // RETURNED status can only be set through the dedicated method
        if ("RETURNED".equalsIgnoreCase(requestDTO.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Use the mark as returned action instead"
            );
        }

        existingItem.setItemName(requestDTO.getItemName());
        existingItem.setDescription(requestDTO.getDescription());
        existingItem.setCategory(requestDTO.getCategory());
        existingItem.setLocation(requestDTO.getLocation());
        existingItem.setStatus(requestDTO.getStatus());
        existingItem.setImageUrl(requestDTO.getImageUrl());

        Item updatedItem = itemRepository.save(existingItem);

        return convertToDTO(updatedItem);
    }

    // Mark item as returned with ownership verification
    @Transactional
    public ItemResponseDTO markItemReturned(Long id, String email) {

        User user = userService.getUserByEmail(email);

        Item existingItem = itemRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Item not found"
                        ));

        if (existingItem.getReportedBy() == null ||
                !existingItem.getReportedBy().getId().equals(user.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to mark this item as returned"
            );
        }

        if (!"LOST".equalsIgnoreCase(existingItem.getStatus()) &&
                !"FOUND".equalsIgnoreCase(existingItem.getStatus())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only LOST or FOUND items can be marked as returned"
            );
        }

        existingItem.setStatus("RETURNED");

        Item updatedItem = itemRepository.save(existingItem);

        return convertToDTO(updatedItem);
    }

    // Delete item and its associated claims
    @Transactional
    public void deleteItem(Long id, String email) {

        User user = userService.getUserByEmail(email);

        Item existingItem = itemRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Item not found"
                        ));

        // Verify item ownership
        if (existingItem.getReportedBy() == null ||
                !existingItem.getReportedBy().getId().equals(user.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to delete this item"
            );
        }

        // Delete all claims associated with this item first
        claimRepository.deleteByItem_Id(id);

        // Delete the item after deleting its claims
        itemRepository.delete(existingItem);
    }

    // Filter by status
    public List<ItemResponseDTO> getItemsByStatusAsDTO(String status) {
        return convertToDTOList(itemRepository.findByStatus(status));
    }

    // Filter by category
    public List<ItemResponseDTO> getItemsByCategoryAsDTO(String category) {
        return convertToDTOList(itemRepository.findByCategory(category));
    }

    // Filter by location
    public List<ItemResponseDTO> getItemsByLocationAsDTO(String location) {
        return convertToDTOList(itemRepository.findByLocation(location));
    }

    // Search by name
    public List<ItemResponseDTO> searchItemsByNameAsDTO(String itemName) {
        return convertToDTOList(
                itemRepository.findByItemNameContainingIgnoreCase(itemName)
        );
    }

    // Filter by status and category
    public List<ItemResponseDTO> getItemsByStatusAndCategoryAsDTO(
            String status, String category) {

        return convertToDTOList(
                itemRepository.findByStatusAndCategory(status, category)
        );
    }

    // Get logged-in user's reports (includes RETURNED items)
    public List<ItemResponseDTO> getMyItemsAsDTO(Long userId) {

        List<Item> items = itemRepository.findByReportedBy_Id(userId);

        return convertToDTOList(items);
    }
}
