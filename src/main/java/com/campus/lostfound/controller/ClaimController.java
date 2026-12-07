
package com.campus.lostfound.controller;

import com.campus.lostfound.dto.ClaimRequestDTO;
import com.campus.lostfound.dto.ClaimResponseDTO;
import com.campus.lostfound.entity.ClaimStatus;
import com.campus.lostfound.entity.User;
import com.campus.lostfound.service.ClaimService;
import com.campus.lostfound.service.JwtService;
import com.campus.lostfound.service.UserService;
import com.campus.lostfound.dto.ClaimContactDTO;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/claims")
@CrossOrigin(
        origins = "http://localhost:5173",
        allowCredentials = "true"
)
public class ClaimController {

    private final ClaimService claimService;
    private final JwtService jwtService;
    private final UserService userService;

    public ClaimController(
            ClaimService claimService,
            JwtService jwtService,
            UserService userService) {

        this.claimService = claimService;
        this.jwtService = jwtService;
        this.userService = userService;
    }

    private String getAuthenticatedEmail(HttpServletRequest request) {

        if (request.getCookies() != null) {

            for (Cookie cookie : request.getCookies()) {

                if ("accessToken".equals(cookie.getName())) {

                    String token = cookie.getValue();

                    if (jwtService.isTokenValid(token)) {
                        return jwtService.extractEmail(token);
                    }
                }
            }
        }

        throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Please login first"
        );
    }

    // Submit a claim
    @PostMapping("/{itemId}")
    public ResponseEntity<ClaimResponseDTO> submitClaim(
            @PathVariable Long itemId,
            @RequestBody ClaimRequestDTO requestDTO,
            HttpServletRequest request) {

        String email = getAuthenticatedEmail(request);

        ClaimResponseDTO response =
                claimService.submitClaim(itemId, requestDTO, email);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get my submitted claims
    @GetMapping("/my-claims")
    public ResponseEntity<List<ClaimResponseDTO>> getMyClaims(
            HttpServletRequest request) {

        String email = getAuthenticatedEmail(request);
        User user = userService.getUserByEmail(email);

        return ResponseEntity.ok(
                claimService.getMyClaims(user.getId())
        );
    }

    // Get claims received on my reported items
    @GetMapping("/incoming")
    public ResponseEntity<List<ClaimResponseDTO>> getIncomingClaims(
            HttpServletRequest request) {

        String email = getAuthenticatedEmail(request);
        User user = userService.getUserByEmail(email);

        return ResponseEntity.ok(
                claimService.getIncomingClaims(user.getId())
        );
    }

    // Approve or reject a claim
    @PatchMapping("/{claimId}/review")
    public ResponseEntity<ClaimResponseDTO> reviewClaim(
            @PathVariable Long claimId,
            @RequestBody Map<String, String> requestBody,
            HttpServletRequest request) {

        String email = getAuthenticatedEmail(request);

        String decision = requestBody.get("status");

        if (decision == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Claim status is required"
            );
        }

        ClaimStatus claimStatus;

        try {
            claimStatus = ClaimStatus.valueOf(
                    decision.trim().toUpperCase()
            );
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status must be APPROVED or REJECTED"
            );
        }

        ClaimResponseDTO response =
                claimService.reviewClaim(claimId, claimStatus, email);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{claimId}/contacts")
public ResponseEntity<ClaimContactDTO> getClaimContacts(
        @PathVariable Long claimId,
        HttpServletRequest request) {

    String email = getAuthenticatedEmail(request);

    ClaimContactDTO contacts =
            claimService.getClaimContacts(claimId, email);

    return ResponseEntity.ok(contacts);
}
}
