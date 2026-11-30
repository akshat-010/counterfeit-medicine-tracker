package com.meditrack.counterfeit.service;

import com.meditrack.counterfeit.model.ScanLog;
import com.meditrack.counterfeit.repository.ScanLogRepository;
import com.meditrack.counterfeit.util.DistanceCalculator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class LocationVerificationService {

    private static final double MAX_ALLOWED_SPEED_KMH = 800.0;

    @Autowired
    private ScanLogRepository repository;

    /**
     * Processes an incoming scan, performs spatial velocity checks against the previous block,
     * cryptographically links the blockchain hash pointers, and saves it permanently.
     */
    public String verifyAndLogScan(String userId, String userRole, String hash, double latitude, double longitude) {
        // 1. Fetch the absolute latest block entry generated for this specific medicine batch
        ScanLog previousScan = repository.findTopByGeneratedHashOrderByBlockIndexDesc(hash);

        // Genesis baseline configuration block hash fallback if this is the first system entry
        String prevHash = (previousScan == null) ? "00000000000000000000000000000000" : previousScan.getBlockHash();
        String status = "GENUINE";

        if (previousScan == null) {
            status = "GENUINE_INITIAL_SCAN";
        } else {
            // 2. Execute Haversine velocity evaluations comparing current metrics vs historical blocks
            double distanceKm = DistanceCalculator.calculateDistance(
                    previousScan.getLatitude(), previousScan.getLongitude(), latitude, longitude
            );

            long secondsBetween = Duration.between(previousScan.getTimestamp(), LocalDateTime.now()).getSeconds();
            double hoursBetween = secondsBetween / 3600.0;

            // Fraud Check 1: Near-instantaneous distance jump (Cloned QR detection)
            if (distanceKm > 10.0 && hoursBetween < (1.0 / 60.0)) { // >10km within 1 minute
                status = "FLAGGED_CLONED_QR_DETECTED";
            }
            // Fraud Check 2: Speed calculation ceiling check
            else if (hoursBetween > 0) {
                double calculatedSpeedKmh = distanceKm / hoursBetween;
                if (calculatedSpeedKmh > MAX_ALLOWED_SPEED_KMH) {
                    status = "FLAGGED_IMPOSSIBLE_SPEED";
                }
            }
        }

        // 3. MINT & PERSIST THE NEW LEDGER BLOCK
        // Matches the ordered constructor signature: userId, userRole, generatedHash, longitude, latitude, previousHash, verificationStatus
        ScanLog newBlock = new ScanLog(userId, userRole, hash, longitude, latitude, prevHash, status);
        repository.save(newBlock);

        return status;
    }

    /**
     * System validation routine to prove ledger consistency to project evaluation panels.
     * Iterates through the stored blocks to confirm hashes match perfectly and links aren't broken.
     */
    public boolean validateChainIntegrity(String medicineHash) {
        List<ScanLog> chain = repository.findByGeneratedHashOrderByBlockIndexAsc(medicineHash);

        for (int i = 1; i < chain.size(); i++) {
            ScanLog current = chain.get(i);
            ScanLog previous = chain.get(i - 1);

            // Check A: Verify block parameters have not been tampered with inside database rows
            if (!current.getBlockHash().equals(current.calculateBlockHash())) {
                return false;
            }
            // Check B: Verify the chain linkage points to the correct ancestor
            if (!current.getPreviousHash().equals(previous.getBlockHash())) {
                return false;
            }
        }
        return true;
    }

    /**
     * Retrieves the complete ordered scan block history for a specific batch hash.
     */
    public List<ScanLog> getScanHistory(String hash) {
        return repository.findByGeneratedHashOrderByBlockIndexAsc(hash);
    }
}
