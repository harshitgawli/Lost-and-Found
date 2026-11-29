
package com.campus.lostfound.service;

import com.campus.lostfound.dto.ItemRequestDTO;
import com.campus.lostfound.dto.ItemResponseDTO;
import com.campus.lostfound.entity.Item;
import com.campus.lostfound.repository.ItemRepository;

import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.ArrayList;
import java.util.List;

@Service
public class ItemService {

    private final ItemRepository itemRepository;

    public ItemService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    // Convert Item Entity into ItemResponseDTO
    private ItemResponseDTO convertToDTO(Item item) {
        return new ItemResponseDTO(item);
    }

    // Convert a list of Item entities into DTOs
    private List<ItemResponseDTO> convertToDTOList(List<Item> items) {

        List<ItemResponseDTO> responseList = new ArrayList<>();

        for (Item item : items) {
            responseList.add(convertToDTO(item));
        }

        return responseList;
    }

    // Create a new item
    public ItemResponseDTO createItem(ItemRequestDTO requestDTO) {

        Item item = new Item();

        item.setItemName(requestDTO.getItemName());
        item.setDescription(requestDTO.getDescription());
        item.setCategory(requestDTO.getCategory());
        item.setLocation(requestDTO.getLocation());
        item.setStatus(requestDTO.getStatus());
        item.setImageUrl(requestDTO.getImageUrl());

        Item savedItem = itemRepository.save(item);

        return convertToDTO(savedItem);
    }

    // Get all items
    public List<ItemResponseDTO> getAllItemsAsDTO() {
        return convertToDTOList(itemRepository.findAll());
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

    // Update an existing item
    public ItemResponseDTO updateItem(Long id, ItemRequestDTO requestDTO) {

        Item existingItem = itemRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Item not found with ID: " + id
                        ));

        existingItem.setItemName(requestDTO.getItemName());
        existingItem.setDescription(requestDTO.getDescription());
        existingItem.setCategory(requestDTO.getCategory());
        existingItem.setLocation(requestDTO.getLocation());
        existingItem.setStatus(requestDTO.getStatus());
        existingItem.setImageUrl(requestDTO.getImageUrl());

        Item updatedItem = itemRepository.save(existingItem);

        return convertToDTO(updatedItem);
    }

    // Delete an item
    public void deleteItem(Long id) {

        if (!itemRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Item not found with ID: " + id
            );
        }

        itemRepository.deleteById(id);
    }

    // Filter items by status
    public List<ItemResponseDTO> getItemsByStatusAsDTO(String status) {
        return convertToDTOList(itemRepository.findByStatus(status));
    }

    // Filter items by category
    public List<ItemResponseDTO> getItemsByCategoryAsDTO(String category) {
        return convertToDTOList(itemRepository.findByCategory(category));
    }

    // Filter items by location
    public List<ItemResponseDTO> getItemsByLocationAsDTO(String location) {
        return convertToDTOList(itemRepository.findByLocation(location));
    }

    // Search items by name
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

}
