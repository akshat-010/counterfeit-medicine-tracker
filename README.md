# 🛡️ MediTrack — Pharmaceutical Supply Chain & Anti-Counterfeit Verification

MediTrack is an enterprise-inspired pharmaceutical supply chain tracking and anti-counterfeit detection system built with **Spring Boot**. It leverages **SHA-256 cryptographic hashing**, **batch-level QR serialization**, and **spatiotemporal velocity analytics** to detect cloned medicine packaging in real time.

---

## 🚀 Key Features

* **Batch-Level Cryptographic Serialization:** Generates unique 256-bit SHA-256 fingerprints (`batchId + medicineName + manufacturer`) and scannable QR codes via **ZXing** for efficient, high-throughput pharmaceutical lot tracking.
* **Real-Time Cloned QR Detection (Haversine Engine):** Evaluates physical distance and elapsed time between consecutive scans. Automatically flags counterfeit duplicates when impossible travel speeds ($>800\text{ km/h}$) or simultaneous distant scans ($>10\text{ km}$ in $<60\text{ seconds}$) occur.
* **Tamper-Evident Scan Ledger:** Stores verification events as an append-only chain of blocks (`SCAN_BLOCKS`), linking each scan to its predecessor via `previousHash` pointers to guarantee ledger integrity.
* **Manufacturer Security Dashboard:** Authenticated portal allowing manufacturers to mint new batches, monitor scan telemetry, and receive instant visual threat alerts with exact breach GPS coordinates and timestamps.
* **Zero-Friction Consumer Scanner:** Mobile-friendly web scanner powered by the **HTML5 Geolocation API**—requiring no external apps, crypto wallets, or gas fees to verify medicine authenticity.

---

## 🏗️ Tech Stack

* **Backend:** Java 17+, Spring Boot, Spring MVC, Spring Data JPA
* **Database:** H2 Relational Database (with ledger integrity validation)
* **Frontend:** Thymeleaf, Tailwind CSS, JavaScript (HTML5 Geolocation)
* **Security & Utilities:** Java `MessageDigest` (SHA-256), Google ZXing (QR Generation), Haversine Spatial Calculator

---

## ⚙️ How It Works

1. **Batch Minting:** A registered manufacturer logs into the dashboard and submits batch details. MediTrack hashes the batch attributes using SHA-256 and generates a downloadable QR code.
2. **Consumer Verification:** A buyer scans the QR code or enters the batch hash on the consumer verification portal. The browser captures live GPS coordinates and submits them to `/api/scan`.
3. **Anomaly Evaluation:** `LocationVerificationService` compares the current GPS coordinates and timestamp against the previous scan block in the ledger:
   * **Valid Velocity:** Marked `GENUINE` and displays an authenticity confirmation.
   * **Spatial Anomaly:** Marked `FLAGGED_CLONED_QR_DETECTED` or `FLAGGED_IMPOSSIBLE_SPEED`, triggering a counterfeit warning for the consumer and an immediate alert on the manufacturer dashboard.

---

## 🛠️ Setup & Local Execution

1. **Clone the repository:**
   ```bash
   git clone [https://github.com/yourusername/meditrack.git](https://github.com/yourusername/meditrack.git)
   cd meditrack

   
