
package com.campus.lostfound.service;

import com.campus.lostfound.dto.ClaimRequestDTO;
import com.campus.lostfound.dto.ClaimResponseDTO;
import com.campus.lostfound.entity.Claim;
import com.campus.lostfound.entity.ClaimStatus;
import com.campus.lostfound.entity.Item;
import com.campus.lostfound.entity.User;
import com.campus.lostfound.repository.ClaimRepository;
import com.campus.lostfound.repository.ItemRepository;
import com.campus.lostfound.dto.ClaimContactDTO;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final ItemRepository itemRepository;
    private final UserService userService;

    public ClaimService(
            ClaimRepository claimRepository,
            ItemRepository itemRepository,
            UserService userService) {

        this.claimRepository = claimRepository;
        this.itemRepository = itemRepository;
        this.userService = userService;
    }

    // Submit a claim
    @Transactional
    public ClaimResponseDTO submitClaim(
            Long itemId,
            ClaimRequestDTO requestDTO,
            String email) {

        User claimant = userService.getUserByEmail(email);

        Item item = itemRepository.findById(itemId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Item not found"
                        ));

        if (item.getReportedBy() != null &&
                item.getReportedBy().getId().equals(claimant.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "You cannot claim your own reported item"
            );
        }

        if (!"LOST".equalsIgnoreCase(item.getStatus()) &&
                !"FOUND".equalsIgnoreCase(item.getStatus())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This item is no longer available for claiming"
            );
        }

        if (claimRepository.existsByItem_IdAndStatus(
                itemId, ClaimStatus.APPROVED)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This item already has an approved claim"
            );
        }

        if (claimRepository.existsByItem_IdAndClaimant_IdAndStatus(
                itemId, claimant.getId(), ClaimStatus.PENDING)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "You already have a pending claim for this item"
            );
        }

        if (requestDTO.getClaimReason() == null ||
                requestDTO.getClaimReason().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please provide a reason for claiming this item"
            );
        }

        Claim claim = new Claim();

        claim.setItem(item);
        claim.setClaimant(claimant);
        claim.setClaimReason(requestDTO.getClaimReason().trim());
        claim.setStatus(ClaimStatus.PENDING);

        return new ClaimResponseDTO(claimRepository.save(claim));
    }

    // Get claims submitted by the logged-in user
    public List<ClaimResponseDTO> getMyClaims(Long userId) {

        return claimRepository.findByClaimant_Id(userId)
                .stream()
                .map(ClaimResponseDTO::new)
                .toList();
    }

    // Get claims for items reported by the logged-in user
    public List<ClaimResponseDTO> getIncomingClaims(Long reporterId) {

        return claimRepository.findByItem_ReportedBy_Id(reporterId)
                .stream()
                .map(ClaimResponseDTO::new)
                .toList();
    }

    // Approve or reject a claim
    @Transactional
    public ClaimResponseDTO reviewClaim(
            Long claimId,
            ClaimStatus decision,
            String email) {

        User reporter = userService.getUserByEmail(email);

        if (decision != ClaimStatus.APPROVED &&
                decision != ClaimStatus.REJECTED) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid claim decision"
            );
        }

        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Claim not found"
                        ));

        // Only the person who reported the item can review claims
        if (claim.getItem().getReportedBy() == null ||
                !claim.getItem().getReportedBy().getId()
                        .equals(reporter.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot review this claim"
            );
        }

        if (claim.getStatus() != ClaimStatus.PENDING) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This claim has already been reviewed"
            );
        }

        if (decision == ClaimStatus.APPROVED) {

            if (!"LOST".equalsIgnoreCase(claim.getItem().getStatus()) &&
                    !"FOUND".equalsIgnoreCase(claim.getItem().getStatus())) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "This item is no longer available"
                );
            }

            if (claimRepository.existsByItem_IdAndStatus(
                    claim.getItem().getId(),
                    ClaimStatus.APPROVED)) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Another claim has already been approved"
                );
            }
        }

        claim.setStatus(decision);

        return new ClaimResponseDTO(claimRepository.save(claim));
    }

    public ClaimContactDTO getClaimContacts(Long claimId, String email) {

    User currentUser = userService.getUserByEmail(email);

    Claim claim = claimRepository.findById(claimId)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Claim not found"));

    // Contacts are available only after approval
    if (claim.getStatus() != ClaimStatus.APPROVED) {
        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Contact details are available only for approved claims");
    }

    User reporter = claim.getItem().getReportedBy();
    User claimant = claim.getClaimant();

    // Only the reporter or claimant can access these contacts
    if (reporter == null ||
        (!reporter.getId().equals(currentUser.getId()) &&
         !claimant.getId().equals(currentUser.getId()))) {

        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "You are not authorized to view these contact details");
    }

    return new ClaimContactDTO(
            reporter.getName(),
            reporter.getContactNumber(),
            claimant.getName(),
            claimant.getContactNumber()
    );
}
}
