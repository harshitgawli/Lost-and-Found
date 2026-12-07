
package com.campus.lostfound.repository;

import com.campus.lostfound.entity.Claim;
import com.campus.lostfound.entity.ClaimStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClaimRepository extends JpaRepository<Claim, Long> {

    List<Claim> findByItem_Id(Long itemId);

    List<Claim> findByClaimant_Id(Long claimantId);

    List<Claim> findByItem_IdAndStatus(
            Long itemId,
            ClaimStatus status
    );

    boolean existsByItem_IdAndClaimant_IdAndStatus(
            Long itemId,
            Long claimantId,
            ClaimStatus status
    );

    boolean existsByItem_IdAndStatus(
            Long itemId,
            ClaimStatus status
    );

    List<Claim> findByItem_ReportedBy_Id(Long userId);

    List<Claim> findByItem_ReportedBy_IdAndStatus(
            Long userId,
            ClaimStatus status
    );

    // Delete all claims associated with an item
    void deleteByItem_Id(Long itemId);
}
