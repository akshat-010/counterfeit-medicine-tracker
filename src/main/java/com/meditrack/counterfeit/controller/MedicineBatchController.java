package com.meditrack.counterfeit.controller;

import com.meditrack.counterfeit.model.MedicineBatch;
import com.meditrack.counterfeit.model.Manufacturer;
import com.meditrack.counterfeit.repository.MedicineBatchRepository;
import com.meditrack.counterfeit.repository.ScanLogRepository;
import com.meditrack.counterfeit.service.CryptoService;
import com.meditrack.counterfeit.service.LocationVerificationService;
import com.meditrack.counterfeit.service.QrService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@RequestMapping("/medicine")
@Controller
public class MedicineBatchController {

    private final QrService qrService;
    private final CryptoService cryptoService;
    private final MedicineBatchRepository medicineBatchRepository;
    private final ScanLogRepository scanLogRepository;
    private final LocationVerificationService verificationService;

    // Cleaned Up: Unified single constructor injection avoids field autowiring lifecycle errors
    public MedicineBatchController(QrService qrService,
                                   CryptoService cryptoService,
                                   MedicineBatchRepository medicineBatchRepository,
                                   ScanLogRepository scanLogRepository,
                                   LocationVerificationService verificationService) {
        this.qrService = qrService;
        this.cryptoService = cryptoService;
        this.medicineBatchRepository = medicineBatchRepository;
        this.scanLogRepository = scanLogRepository;
        this.verificationService = verificationService;
    }

    /**
     * SECURED ROUTE: Serves medicine batch input form and automatically pre-fills logged manufacturer data.
     */
    @GetMapping("/input")
    public String showMedicineInput(HttpSession session, Model model) {
        Manufacturer currentMfg = (Manufacturer) session.getAttribute("loggedInManufacturer");

        // Security Check: If no active manufacturer session exists, redirect them to sign in
        if (currentMfg == null) {
            return "redirect:/manufacturer/login";
        }

        MedicineBatch batch = new MedicineBatch();
        // Natively auto-fetch contextual variables from active user state
        batch.setUserId(currentMfg.getId());
        batch.setManufacturer(currentMfg.getCompanyName());

        model.addAttribute("medicineBatch", batch);
        model.addAttribute("mfgDisplayId", currentMfg.getDisplayId()); // Renders clean string asset (e.g. MFG-0001)

        return "medicine/input";
    }

    /**
     * SECURED ROUTE: Processes data form input, generates blockchain SHA-256 ID, and commits to H2 tables.
     */
    @PostMapping("/input")
    public String handleMedicineInput(MedicineBatch medicineBatch, RedirectAttributes redirectAttributes) {
        System.out.println("Medicine Details: " + medicineBatch.toString());

        // 1. Calculate the core cryptographic SHA-256 identifier hash
        String hash = cryptoService.generateMedicineHash(medicineBatch);
        System.out.println("Generated Primary Key Hash: " + hash);

        // 2. Set the calculated hash to our primary key column before persistence
        medicineBatch.setGeneratedHash(hash);

        // 3. PERSIST RAW ASSET DATA DIRECTLY TO DATABASE
        medicineBatchRepository.save(medicineBatch);

        // 4. Pass hash securely across the redirect pipeline
        redirectAttributes.addFlashAttribute("medicineHash", hash);

        return "redirect:/medicine/result";
    }

    /**
     * SECURED ROUTE: Visual management center tracking live global block nodes streams and validation alerts.
     */
    @GetMapping("/dashboard")
    public String showManufacturerDashboard(HttpSession session, Model model) {
        Manufacturer currentMfg = (Manufacturer) session.getAttribute("loggedInManufacturer");
        if (currentMfg == null) {
            return "redirect:/manufacturer/login";
        }

        // Populate analytics dashboard grids directly out of database indexes
        model.addAttribute("totalScans", scanLogRepository.count());
        model.addAttribute("totalBatches", medicineBatchRepository.count());

        // Dynamic Count: Linked directly to the updated repository method signature
        model.addAttribute("activeAlerts", scanLogRepository.countActiveAlerts());

        // Collection Query: Retrieves the 10 newest block log entries for the data stream grid
        model.addAttribute("recentScans", scanLogRepository.findFirst10ByOrderByTimestampDesc());
        model.addAttribute("companyName", currentMfg.getCompanyName());

        return "medicine/dashboard";
    }

    /**
     * 1. This endpoint serves your Thymeleaf HTML view safely.
     */
    @GetMapping("/result")
    public String showResultPage() {
        return "medicine/result";
    }

    /**
     * 2. This dedicated image stream endpoint is called directly by your HTML view.
     */
    @GetMapping(value = "/qr-image", produces = MediaType.IMAGE_PNG_VALUE)
    @ResponseBody
    public byte[] renderQrCode(@RequestParam("hash") String hash) {
        try {
            // Local area network endpoint routing target for physical phone terminal debugging
            String dynamicVerificationUrl = "https://med-counterfeit-tracker.test:8443/consumer/verify?hash=" + hash;
            return qrService.generateQrCodeBytes(dynamicVerificationUrl, 300, 300);
        } catch (Exception e) {
            e.printStackTrace();
            return new byte[0];
        }
    }

}
