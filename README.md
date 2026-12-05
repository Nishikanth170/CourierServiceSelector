# Courier Service Type Selector (ACSE01 — Problem 06)

**Institution:** Institute of Aeronautical Engineering (IARE), Hyderabad  
**Course:** Object-Oriented Programming (ACSE01) — AAT-II Hackathon  
**Theme:** Logistics and Smart Transport  

---

## 1. Required Software

No external libraries, databases, Maven/Gradle builds, or frameworks are needed. You only need:

1. **Java Development Kit (JDK) 11 or higher** (JDK 17 or JDK 21 recommended)
   - Download from [Oracle JDK](https://www.oracle.com/java/technologies/downloads/) or [Eclipse Temurin (Adoptium)](https://adoptium.net/).
   - *Verify installation:* Open a terminal/command prompt and run `java -version` and `javac -version`.
2. **Any Modern Web Browser** (Google Chrome, Microsoft Edge, Firefox, or Brave) to view the HTML/CSS front end.
3. **Code Editor / IDE (Optional):** Visual Studio Code, IntelliJ IDEA, Eclipse, or even Notepad.

---

## 2. Project Folder Structure

Create a single folder named `CourierServiceSelector` and place all **9 files** directly inside it (do not create subfolders):

```text
CourierServiceSelector/
├── InvalidInputException.java   # Custom checked exception for validation
├── Zone.java                    # Enum with LOCAL, REGIONAL, NATIONAL multipliers
├── Shipment.java                # Abstract base class with encapsulation & abstract methods
├── StandardShipment.java        # Subclass for Standard courier service
├── ExpressShipment.java         # Subclass for Express courier service
├── SameDayShipment.java         # Subclass for Same-Day courier service (Local only)
├── QuoteService.java            # Service factory & ArrayList<Shipment> comparator
├── Main.java                    # Entry point: built-in HttpServer + Console menu fallback
└── index.html                   # Clean HTML/CSS front end
```

---

## 3. Step-by-Step Setup & Execution Guide

### Option A: Using Command Prompt / PowerShell / Terminal (Fastest)

1. **Create the project folder** and save all 9 files above inside `CourierServiceSelector`.
2. **Open a terminal** inside the `CourierServiceSelector` folder:
   - *Windows:* Open the folder in File Explorer, click the address bar, type `cmd` (or `powershell`), and press **Enter**.
   - *macOS / Linux:* Open Terminal and run `cd path/to/CourierServiceSelector`.
3. **Compile all Java files:**
   ```bash
   javac *.java
   ```
   *(If there are no errors, `.class` files will be generated in the same folder.)*
4. **Run the application:**
   ```bash
   java Main
   ```
5. **Open the Web Interface:**
   - Open your web browser and go to: **`http://localhost:8080`**
   - You can also use the **Console Menu** directly in your terminal window at the same time!

---

### Option B: Using Visual Studio Code (VS Code)

1. Install the **Extension Pack for Java** by Microsoft in VS Code.
2. Click **File → Open Folder...** and select `CourierServiceSelector`.
3. Open `Main.java` and click the **Run** button above `public static void main(String[] args)`.
4. Open **`http://localhost:8080`** in your browser.

---

## 4. Demonstration & Viva Test Cases

Use either the **Quick Demo Test Cases** buttons on the web page or the console menu to demonstrate all evaluation criteria:

| Test Case | Service | Weight | Zone | Expected Result |
| :--- | :--- | :--- | :--- | :--- |
| **Sample 1 (Normal)** | Standard | `2` kg | `LOCAL` | **₹110.00** (`2–3 days`) |
| **Sample 2 (Normal)** | Express | `5` kg | `REGIONAL` | **₹615.00** (`1–2 days`) |
| **Sample 3 (Normal)** | Same-Day | `3` kg | `LOCAL` | **₹460.00** (`Within 6 hours`) |
| **Boundary Case** | Same-Day | `10` kg | `LOCAL` | **₹1300.00** (`Within 6 hours` — exact max limit passes) |
| **Invalid Zone Rule** | Same-Day | `3` kg | `NATIONAL` | Rejected: *"Same-Day service is available for LOCAL zone deliveries only."* |
| **Overweight Limit** | Express | `35` kg | `LOCAL` | Rejected: *"Express supports a maximum weight of 30 kg."* |
| **Zero / Negative** | Standard | `0` or `-2` | `LOCAL` | Rejected: *"Parcel weight must be greater than 0 kg."* |
| **Non-Numeric Input** | Standard | `abc` | `LOCAL` | Rejected: *"Weight must be a valid number (e.g., 2.5)."* |
