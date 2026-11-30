package com.meditrack.counterfeit.controller;

import com.meditrack.counterfeit.repository.MedicineBatchRepository;
import com.meditrack.counterfeit.service.LocationVerificationService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.LuminanceSource;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.Result;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;

@RequestMapping("/consumer")
@Controller
public class ConsumerController {

    private final MedicineBatchRepository medicineBatchRepository;
    private final LocationVerificationService verificationService;

    public ConsumerController(MedicineBatchRepository medicineBatchRepository,
                              LocationVerificationService verificationService) {
        this.medicineBatchRepository = medicineBatchRepository;
        this.verificationService = verificationService;
    }

    /**
     * PUBLIC ROUTE: Serves the isolated camera scanner portal view frame.
     * Accessible via: https://med-counterfeit-tracker.test:8443/consumer/scan
     */
    @GetMapping("/scan")
    public String showConsumerScannerPage() {
        return "consumer/scan"; // Maps to templates/consumer/scan.html
    }

    /**
     * PUBLIC CONSUMER ROUTE: Handles live verification scans from the consumer camera portal.
     * Accessible via: https://med-counterfeit-tracker.test:8443/consumer/verify
     */
    @GetMapping("/verify")
    public String verifyMedicineQr(@RequestParam("hash") String hash,
                                   @RequestParam(value = "lat", defaultValue = "0.0") double lat,
                                   @RequestParam(value = "lon", defaultValue = "0.0") double lon,
                                   HttpServletRequest request,
                                   Model model) {

        // Sanitize inbound text payload to match database hexadecimal formatting rules
        String sanitizedHash = (hash != null) ? hash.trim().toLowerCase() : "";

        // === ADD THESE DEBUG LOGS ===
        System.out.println("========== MEDITRACK LIVE DEBUG ==========");
        System.out.println("1. Scanned Value Inbound: '" + hash + "'");
        System.out.println("2. Total Characters Length: " + (hash != null ? hash.length() : 0));

        boolean systemRecordExists = medicineBatchRepository.existsById(sanitizedHash);
        System.out.println("3. Verification Index Match Found? -> " + systemRecordExists);
        System.out.println("==========================================");

        if (!systemRecordExists) {
            model.addAttribute("message", "🚨 REJECTED: This QR fingerprint does not exist in our central database registry!");
            model.addAttribute("status", "DANGER");
            return "consumer/verify-result";
        }

        String userMessage;
        String verificationResult;

        // Check if location data was blocked/missing (0.0, 0.0)
        if (lat == 0.0 && lon == 0.0) {
            String clientIp = request.getRemoteAddr();
            // Log the scan normally but skip velocity tracking checks
            verificationService.verifyAndLogScan("CONSUMER_USER", "CONSUMER", sanitizedHash, 0.0, 0.0);

            userMessage = "✅ SUCCESS: This medicine batch is authentic. (Note: Location was disabled, velocity tracking skipped).";
            verificationResult = "GENUINE_WITHOUT_LOCATION";
        } else {
            // Run full velocity checks if real coordinates are provided
            verificationResult = verificationService.verifyAndLogScan("CONSUMER_USER", "CONSUMER", sanitizedHash, lat, lon);

            userMessage = "✅ SUCCESS: This medicine batch is verified as fully genuine.";
            if (verificationResult.equals("FLAGGED_CLONED_QR_DETECTED")) {
                userMessage = "🚨 WARNING: Clone activity suspected! This specific code has been scanned almost instantly in a conflicting location.";
            } else if (verificationResult.equals("FLAGGED_IMPOSSIBLE_SPEED")) {
                userMessage = "⚠️ CRITICAL ALERT: Impossible transportation speed flagged. This product package layout might be duplicated.";
            }
        }

        model.addAttribute("message", userMessage);
        model.addAttribute("status", verificationResult);
        return "consumer/verify-result";
    }

    /**
     * PUBLIC SERVER-SIDE ROUTE: Receives uploaded image snapshots from the frontend,
     * streams bytes into buffered matrices, and extracts data with local ZXing dependencies.
     */
    @PostMapping("/decode-upload")
    @ResponseBody
    public ResponseEntity<String> handleImageUploadAndDecode(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Empty upload package content.");
            }

            // Stream file metadata directly into system memory buffer blocks
            BufferedImage bufferedImage = ImageIO.read(file.getInputStream());
            if (bufferedImage == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid or malformed snapshot image layout.");
            }

            LuminanceSource source = new BufferedImageLuminanceSource(bufferedImage);
            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));

            // Execute server side ZXing matrix extraction evaluations
            Result result = new MultiFormatReader().decode(bitmap);
            String decodedStringText = result.getText();

            System.out.println("====== SERVER-SIDE DECODER LOG ======");
            System.out.println("Extracted Data String Matrix: " + decodedStringText);
            System.out.println("=====================================");

            return ResponseEntity.ok(decodedStringText);
        } catch (Exception e) {
            System.out.println("Server side ZXing parsing warning: No barcode discovered inside input image matrix context.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to capture or read a clear QR matrix label.");
        }
    }
}
