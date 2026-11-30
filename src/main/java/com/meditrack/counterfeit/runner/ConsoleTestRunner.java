package com.meditrack.counterfeit.runner;

import com.meditrack.counterfeit.model.MedicineBatch;
import com.meditrack.counterfeit.repository.MedicineBatchRepository; // Make sure this import matches your package
import com.meditrack.counterfeit.service.CryptoService;
import com.meditrack.counterfeit.service.LocationVerificationService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// COMMENT THIS OUT to stop Spring from registering and running this class automatically:
//@Component // Tells Spring Boot to manage this test class and run it automatically on startup
public class ConsoleTestRunner implements CommandLineRunner {

    private final CryptoService cryptoService;
    private final LocationVerificationService verificationService;
    private final MedicineBatchRepository medicineBatchRepository; // Added repository to save batches first

    public ConsoleTestRunner(CryptoService cryptoService,
                             LocationVerificationService verificationService,
                             MedicineBatchRepository medicineBatchRepository) {
        this.cryptoService = cryptoService;
        this.verificationService = verificationService;
        this.medicineBatchRepository = medicineBatchRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("\n================🚀 CRYPTO & BLOCKCHAIN LEDGER TEST START 🚀================\n");

        // 1. Initialize 5 Test Medicine Batches
        MedicineBatch medBa1 = new MedicineBatch(12345L, "Paracetamol", "2026-150", "ParaMed");
        MedicineBatch medBa2 = new MedicineBatch(12346L, "Ibuprofen", "2026-151", "HealthCorp");
        MedicineBatch medBa3 = new MedicineBatch(12347L, "Aspirin", "2026-152", "PharmaPlus");
        MedicineBatch medBa4 = new MedicineBatch(12348L, "Amoxicillin", "2026-153", "BioCare");
        MedicineBatch medBa5 = new MedicineBatch(12349L, "Cetirizine", "2026-154", "MediLife");

        // 2. Generate SHA-256 Identifiers and save batches to the database FIRST
        medBa1.setGeneratedHash(cryptoService.generateMedicineHash(medBa1));
        medBa2.setGeneratedHash(cryptoService.generateMedicineHash(medBa2));
        medBa3.setGeneratedHash(cryptoService.generateMedicineHash(medBa3));
        medBa4.setGeneratedHash(cryptoService.generateMedicineHash(medBa4));
        medBa5.setGeneratedHash(cryptoService.generateMedicineHash(medBa5));

        medicineBatchRepository.save(medBa1);
        medicineBatchRepository.save(medBa2);
        medicineBatchRepository.save(medBa3);
        medicineBatchRepository.save(medBa4);
        medicineBatchRepository.save(medBa5);

        System.out.println("✅ All 5 Medicine Batches successfully registered in database.");

        // 3. Simulate Consumer QR Scanning Stream (1 unique scan per batch across requested locations)
        String result1 = verificationService.verifyAndLogScan("User-end", "Consumer", medBa1.getGeneratedHash(), 28.6139, 77.2090); // Delhi
        System.out.println("result 1 (Delhi): " + result1);

        String result2 = verificationService.verifyAndLogScan("User-end", "Consumer", medBa2.getGeneratedHash(), 19.9975, 73.7898); // Nashik
        System.out.println("result 2 (Nashik): " + result2);

        String result3 = verificationService.verifyAndLogScan("User-end", "Consumer", medBa3.getGeneratedHash(), 18.5204, 73.8567); // Pune
        System.out.println("result 3 (Pune): " + result3);

        String result4 = verificationService.verifyAndLogScan("User-end", "Consumer", medBa4.getGeneratedHash(), 13.0827, 80.2707); // Chennai
        System.out.println("result 4 (Chennai): " + result4);

        String result5 = verificationService.verifyAndLogScan("User-end", "Consumer", medBa5.getGeneratedHash(), 28.5355, 77.3910); // Noida
        System.out.println("result 5 (Noida): " + result5);

        // 4. Test Cryptographic Ledger Integrity Check
        boolean isChainValid = verificationService.validateChainIntegrity(medBa1.getGeneratedHash());
        System.out.println("\n🔗 Blockchain Validation Integrity Status: " + (isChainValid ? "PASSED (Secure)" : "BROKEN (Tampered)"));

        System.out.println("\n=========================================================================\n");
    }
}