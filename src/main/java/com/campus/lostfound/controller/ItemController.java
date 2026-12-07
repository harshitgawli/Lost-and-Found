
package com.campus.lostfound.controller;

import com.campus.lostfound.dto.ItemRequestDTO;
import com.campus.lostfound.dto.ItemResponseDTO;
import com.campus.lostfound.entity.User;
import com.campus.lostfound.service.ItemService;
import com.campus.lostfound.service.JwtService;
import com.campus.lostfound.service.UserService;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.List;

@CrossOrigin(
    origins = "http://localhost:5173",
    allowCredentials = "true"
)
@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final ItemService itemService;
    private final JwtService jwtService;
    private final UserService userService;

    public ItemController(
            ItemService itemService,
            JwtService jwtService,
            UserService userService) {

        this.itemService = itemService;
        this.jwtService = jwtService;
        this.userService = userService;
    }

    // Validate login and extract email
    private String getAuthenticatedEmail(String token) {

        if (token == null || !jwtService.isTokenValid(token)) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Please login first"
            );
        }

        return jwtService.extractEmail(token);
    }

    // Create a new item
    @PostMapping
    public ResponseEntity<ItemResponseDTO> createItem(
            @RequestBody ItemRequestDTO requestDTO,
            @CookieValue(value = "accessToken", required = false)
            String token) {

        String email = getAuthenticatedEmail(token);

        ItemResponseDTO response =
                itemService.createItem(requestDTO, email);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get all active LOST and FOUND items
    @GetMapping
    public List<ItemResponseDTO> getAllItems() {
        return itemService.getAllItemsAsDTO();
    }

    // Get only returned items
    @GetMapping("/returned")
    public List<ItemResponseDTO> getReturnedItems() {
        return itemService.getReturnedItemsAsDTO();
    }

    // Get item by ID
    @GetMapping("/{id}")
    public ItemResponseDTO getItemById(@PathVariable Long id) {
        return itemService.getItemByIdAsDTO(id);
    }

    // Mark an item as returned - owner only
    @PatchMapping("/{id}/return")
    public ResponseEntity<ItemResponseDTO> markItemReturned(
            @PathVariable Long id,
            @CookieValue(value = "accessToken", required = false)
            String token) {

        String email = getAuthenticatedEmail(token);

        ItemResponseDTO response =
                itemService.markItemReturned(id, email);

        return ResponseEntity.ok(response);
    }

    // Update an existing item - owner only
    @PutMapping("/{id}")
    public ResponseEntity<ItemResponseDTO> updateItem(
            @PathVariable Long id,
            @RequestBody ItemRequestDTO requestDTO,
            @CookieValue(value = "accessToken", required = false)
            String token) {

        String email = getAuthenticatedEmail(token);

        ItemResponseDTO response =
                itemService.updateItem(id, requestDTO, email);

        return ResponseEntity.ok(response);
    }

    // Delete an item - owner only
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteItem(
            @PathVariable Long id,
            @CookieValue(value = "accessToken", required = false)
            String token) {

        String email = getAuthenticatedEmail(token);

        itemService.deleteItem(id, email);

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

    // Advanced filter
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

    // Get logged-in user's reports (includes returned items)
    @GetMapping("/my-reports")
    public ResponseEntity<?> getMyReports(
            @CookieValue(value = "accessToken", required = false)
            String token) {

        String email = getAuthenticatedEmail(token);

        User user = userService.getUserByEmail(email);

        List<ItemResponseDTO> reports =
                itemService.getMyItemsAsDTO(user.getId());

        return ResponseEntity.ok(reports);
    }
}
