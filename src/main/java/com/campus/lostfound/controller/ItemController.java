
package com.campus.lostfound.controller;

import com.campus.lostfound.dto.ItemRequestDTO;
import com.campus.lostfound.dto.ItemResponseDTO;
import com.campus.lostfound.entity.Item;
import com.campus.lostfound.service.ItemService;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.List;

@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    // Create a new item
    @PostMapping
    public ItemResponseDTO createItem(
            @RequestBody ItemRequestDTO requestDTO) {

        return itemService.createItem(requestDTO);
    }

    // Get all items
    @GetMapping
    public List<ItemResponseDTO> getAllItems() {
        return itemService.getAllItemsAsDTO();
    }

   

    // Get item by ID
    @GetMapping("/{id}")
    public ItemResponseDTO getItemById(@PathVariable Long id) {
        return itemService.getItemByIdAsDTO(id);
    }

    // Update an existing item
    @PutMapping("/{id}")
    public ItemResponseDTO updateItem(
            @PathVariable Long id,
            @RequestBody ItemRequestDTO requestDTO) {

        return itemService.updateItem(id, requestDTO);
    }

    // Delete an item
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteItem(@PathVariable Long id) {

        itemService.deleteItem(id);

        return ResponseEntity.ok("Item deleted successfully!");
    }

    // Filter items by status
    @GetMapping("/filter")
    public List<ItemResponseDTO> getItemsByStatus(
            @RequestParam String status) {

        return itemService.getItemsByStatusAsDTO(status);
    }

    // Filter items by category
    @GetMapping("/filter/category")
    public List<ItemResponseDTO> getItemsByCategory(
            @RequestParam String category) {

        return itemService.getItemsByCategoryAsDTO(category);
    }

    // Filter items by location
    @GetMapping("/filter/location")
    public List<ItemResponseDTO> getItemsByLocation(
            @RequestParam String location) {

        return itemService.getItemsByLocationAsDTO(location);
    }

    // Search items by name
    @GetMapping("/search")
    public List<ItemResponseDTO> searchItems(
            @RequestParam String name) {

        return itemService.searchItemsByNameAsDTO(name);
    }

    // Advanced filter by status and category
    @GetMapping("/filter/advanced")
    public List<ItemResponseDTO> advancedFilter(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String category) {

        if (status != null && category != null) {
            return itemService.getItemsByStatusAndCategoryAsDTO(
                    status, category);
        }

        if (status != null) {
            return itemService.getItemsByStatusAsDTO(status);
        }

        if (category != null) {
            return itemService.getItemsByCategoryAsDTO(category);
        }

        return itemService.getAllItemsAsDTO();
    }
}
