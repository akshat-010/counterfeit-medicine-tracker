package com.meditrack.counterfeit.repository;

import com.meditrack.counterfeit.model.ScanLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ScanLogRepository extends JpaRepository<ScanLog, Long> {

    List<ScanLog> findByGeneratedHashOrderByBlockIndexAsc(String generatedHash);

    ScanLog findTopByGeneratedHashOrderByBlockIndexDesc(String generatedHash);

    /**
     * 📊 DASHBOARD ANALYTICS: Fetch critical duplicate or cloned alerts across all batches.
     * Looks for any verification status starting with 'FLAGGED_' ordered by newest scans first.
     */
//    @Query("SELECT s FROM ScanLog s WHERE s.verificationStatus LIKE 'FLAGGED%' ORDER BY s.timestamp DESC")
//    List<ScanLog> findActiveAlerts();

    // FIX 1: Change return type from List<ScanLog> to long for your controller card dashboard metric
    @Query("SELECT COUNT(s) FROM ScanLog s WHERE s.verificationStatus LIKE 'FLAGGED%'")
    long countActiveAlerts();

    /**
     * 🔗 BLOCKCHAIN EXPLORER: Streams the absolute newest ledger blocks globally across your system.
     */
//    @Query("SELECT s FROM ScanLog s ORDER BY s.timestamp DESC")
//    List<ScanLog> findRecentScanBlocks();

    // Forces the database engine to only pull the 10 newest block records
    List<ScanLog> findFirst10ByOrderByTimestampDesc();
}
