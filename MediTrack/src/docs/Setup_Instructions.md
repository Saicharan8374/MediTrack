

# Setup Instructions — MediTrack

## Prerequisites

| Tool | Version | Download |
|---|---|---|
| JDK | 17+ (LTS recommended) | https://adoptium.net |
| Git | Any | https://git-scm.com |

---

## Step 1: Install JDK

### Windows
1. Download JDK 17+ from https://adoptium.net
2. Run the installer.
3. Set `JAVA_HOME`:
    - Control Panel → System → Advanced → Environment Variables
    - New System Variable: `JAVA_HOME` = `C:\Program Files\Eclipse Adoptium\jdk-17...`
    - Add to `PATH`: `%JAVA_HOME%\bin`
4. Verify: open Command Prompt → `java -version`

### macOS
```bash
brew install --cask temurin@17
java -version
```

### Linux (Ubuntu/Debian)
```bash
sudo apt update
sudo apt install openjdk-17-jdk
java -version
```

Expected output:
```
openjdk version "17.x.x" ...
```

---

## Step 2: Clone the Repository

```bash
git clone https://github.com//meditrack.git
cd meditrack
```

---

## Step 3: Project Structure

```
meditrack/
├── src/main/java/com/airtribe/meditrack/
│   ├── Main.java
│   ├── constants/
│   ├── entity/
│   ├── service/
│   ├── util/
│   ├── exception/
│   ├── interfaces/
│   └── test/
├── docs/
│   ├── JVM_Report.md
│   ├── Setup_Instructions.md
│   └── Design_Decisions.md
├── data/           ← auto-created on first save
├── compile.sh
└── README.md
```

---

## Step 4: Compile

### Using the provided script (Linux/macOS)
```bash
chmod +x compile.sh
./compile.sh
```

### Manual compilation
```bash
# Create output directory
mkdir -p out

# Find all Java files
find src -name "*.java" > sources.txt

# Compile
javac -d out @sources.txt

echo "Compilation complete."
```

---

## Step 5: Run

### Normal run (with sample data)
```bash
java -cp out com.airtribe.meditrack.Main
```

### Load persisted CSV data
```bash
java -cp out com.airtribe.meditrack.Main --loadData
```

### Run automated tests
```bash
java -cp out com.airtribe.meditrack.Main --runTests
```

---

## Step 6: Verify Output

On first run you should see:
```
[Constants] Loaded: TAX_RATE=0.18, CONSULTATION_FEE=500.0, SPECIALIST_FEE=1000.0
[Person] Entity class loaded.
[Doctor] Doctor class initialized.
[Patient] Patient class initialized.
[IdGenerator] Singleton instance created (eager).
[DataStore] Created store: PatientStore
...
╔══════════════════════════════════════╗
║       MediTrack — Clinic Manager      ║
╚══════════════════════════════════════╝

══════════════ MAIN MENU ══════════════
  1. Patient Management
  ...
```

---

## Troubleshooting

| Problem | Solution |
|---|---|
| `javac: command not found` | Ensure `JAVA_HOME/bin` is on PATH |
| `Error: Could not find class Main` | Ensure you compiled with `-d out` and run from project root |
| `java.lang.UnsupportedClassVersionError` | Your JRE is older than JDK used to compile — upgrade JRE |
| CSV files not saving | Ensure write permission on project directory |