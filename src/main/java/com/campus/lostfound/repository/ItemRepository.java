
package com.campus.lostfound.repository;

import java.util.List;

import com.campus.lostfound.entity.Item;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemRepository extends JpaRepository<Item, Long> {

    List<Item> findByStatus(String status);

    List<Item> findByCategory(String category);

    List<Item> findByLocation(String location);

    List<Item> findByItemNameContainingIgnoreCase(String itemName);

    List<Item> findByStatusAndCategory(String status, String category);

    List<Item> findByReportedBy_Id(Long userId);

    // Fetch active LOST and FOUND items
    List<Item> findByStatusIn(List<String> statuses);

    // Fetch only returned items
    List<Item> findByStatusIgnoreCase(String status);
}
