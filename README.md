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
   git clone [https://github.com/yourusername/meditrack.git](https://github.com/akshat-010/counterfeit-medicine-tracker.git)
   cd meditrack

---

WEB APP ENDPOINTS:

http://localhost:8080/manufacturer/register
<img width="765" height="760" alt="Screenshot 2026-11-30 174713" src="https://github.com/user-attachments/assets/4fbb99d8-f782-46c0-a26e-9d265b3cc5eb" />
<img width="648" height="670" alt="Screenshot 2026-11-30 175220" src="https://github.com/user-attachments/assets/b8f9ac44-4b4b-4ef5-af60-1881d32a0a81" />

http://localhost:8080/manufacturer/registration-success
<img width="787" height="652" alt="image" src="https://github.com/user-attachments/assets/19995f25-ed13-48f3-bbc9-75efac2eabd3" />

http://localhost:8080/manufacturer/login
<img width="803" height="722" alt="Screenshot 2026-11-30 175339" src="https://github.com/user-attachments/assets/417dc32e-4168-495e-9ca5-60702407be96" />

http://localhost:8080/medicine/dashboard
<img width="1576" height="862" alt="image" src="https://github.com/user-attachments/assets/0be55fda-2c0e-41ac-a6c6-404fa4a7b9b8" />

http://localhost:8080/medicine/input                       
<img width="630" height="657" alt="image" src="https://github.com/user-attachments/assets/9b3239cc-f12e-4a91-a310-070abba24f58" />

http://localhost:8080/medicine/result             
<img width="622" height="802" alt="image" src="https://github.com/user-attachments/assets/68f6a3d5-3368-4b29-97a9-147db05c988f" />

http://localhost:8080/consumer/scan              
<img width="746" height="704" alt="Screenshot 2026-11-30 182820" src="https://github.com/user-attachments/assets/e27552eb-caf4-4a09-ba71-c5dcdd6aff85" />
<img width="667" height="636" alt="Screenshot 2026-11-30 184015" src="https://github.com/user-attachments/assets/4e697cf4-a926-495e-9963-884a9e548177" />

http://localhost:8080/consumer/verify
1. on alert scan                   
<img width="681" height="493" alt="image" src="https://github.com/user-attachments/assets/07cd8ee4-5a6d-42b6-a734-4dcdc70bd065" />    

2. on valid scan               
<img width="785" height="466" alt="image" src="https://github.com/user-attachments/assets/1e750de1-3b8e-4484-a7a6-ac40bf480de3" />     
      
http://localhost:8080/medicine/dashboard  -- flags alert
<img width="1570" height="640" alt="image" src="https://github.com/user-attachments/assets/58dcdb23-731e-44e0-a57b-fdee372594f3" />

http://localhost:8080/h2-console                          
<img width="578" height="450" alt="image" src="https://github.com/user-attachments/assets/12fac846-5fdf-4760-9c7d-6e6bf94429f8" />




