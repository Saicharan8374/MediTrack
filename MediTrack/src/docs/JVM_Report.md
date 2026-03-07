#JVM Report — MediTrack

## 1. Class Loader Subsystem

The JVM's Class Loader is responsible for loading `.class` files into memory at runtime. It operates in three phases:

**Loading** → **Linking** → **Initialization**

There are three built-in class loaders arranged in a delegation (parent-first) hierarchy:

| Loader | Loads |
|---|---|
| Bootstrap ClassLoader | Core Java classes (`java.lang.*`, `java.util.*`) from `rt.jar` / `jmods` |
| Extension ClassLoader | Classes from `$JAVA_HOME/lib/ext` |
| Application ClassLoader | Application `.class` files from the classpath |

In MediTrack, when `Main.class` is first referenced, the Application ClassLoader loads it. When `Main` references `java.util.Scanner`, the Bootstrap ClassLoader already has it cached.

---

## 2. Runtime Data Areas

### 2.1 Heap
- Shared among all threads.
- Stores all **object instances** and **arrays**.
- In MediTrack: every `Patient`, `Doctor`, `Appointment`, `Bill`, `DataStore` object lives here.
- Divided into **Young Generation** (Eden + Survivor spaces) and **Old Generation**.
- Subject to **Garbage Collection** (GC).

### 2.2 Stack (JVM Stack)
- Each thread has its own private stack.
- Stores **stack frames** — one per method invocation.
- Each frame holds: local variables, operand stack, reference to the current method's class.
- In MediTrack: when `patientService.addPatient(...)` is called, a new frame is pushed. When it returns, the frame is popped.
- Throws `StackOverflowError` on infinite recursion.

### 2.3 Method Area (Metaspace in Java 8+)
- Shared across threads.
- Stores **class metadata**: bytecode, field/method info, static variables, constant pool.
- In MediTrack: `Constants.TAX_RATE` (a static final) lives in the Method Area.
- The `static {}` blocks in `Person`, `Doctor`, `Patient`, `Constants` run here during class initialization.

### 2.4 PC Register (Program Counter)
- Each thread has its own PC Register.
- Holds the **address of the currently executing JVM instruction**.
- For native methods, the PC is undefined.

### 2.5 Native Method Stack
- Supports execution of **native (non-Java) methods** written in C/C++.
- Used by `System.currentTimeMillis()`, file I/O operations in CSVUtil, etc.

---

## 3. Execution Engine

The Execution Engine reads bytecode instructions from the Method Area and executes them.

Components:
- **Interpreter**: Reads and executes bytecode **one instruction at a time**. Fast startup but slow execution for repeated code.
- **JIT Compiler (Just-In-Time)**: Identifies **hot spots** (frequently executed code paths) and compiles them to **native machine code** at runtime. This compiled code is cached and reused, dramatically improving performance.
- **Garbage Collector**: Manages heap memory. Reclaims memory occupied by unreachable objects (e.g., a `Patient` object with no references).

---

## 4. JIT Compiler vs Interpreter

| Feature | Interpreter | JIT Compiler |
|---|---|---|
| Execution | Line-by-line bytecode | Compiles to native machine code |
| Startup time | Fast | Slightly slower (compilation overhead) |
| Runtime performance | Slower (repeated translation) | Much faster (native code reuse) |
| Use case | Initial execution, rarely-called code | Hot methods (called frequently) |

**In MediTrack context**: The menu loop in `Main.java` runs repeatedly. After a few iterations, the JIT compiler will compile it to native code. Similarly, `DataStore.findWhere()` used heavily in search operations would be JIT-compiled.

The **HotSpot JVM** uses **C1 (Client Compiler)** for quick compilation and **C2 (Server Compiler)** for deeply optimized code of the hottest methods.

---

## 5. "Write Once, Run Anywhere" (WORA)

Java achieves platform independence through the concept of the **Java Virtual Machine**:

1. Java source code (`.java`) is compiled by `javac` into **platform-neutral bytecode** (`.class` files).
2. The bytecode is **not native machine code** — it's an intermediate representation.
3. Each operating system has its own **JVM implementation** (Windows JVM, Linux JVM, macOS JVM).
4. The JVM on each platform **interprets or JIT-compiles** the same bytecode into the appropriate native instructions.

```
MediTrack.java  →  [javac]  →  Main.class (bytecode)
                                    ↓
                         ┌──────────┼──────────┐
                    Windows JVM  Linux JVM  macOS JVM
                         ↓           ↓          ↓
                    Native x64   Native x64  Native ARM
```

**In MediTrack**: The same compiled `.class` files can run on any machine with a compatible JVM without recompilation. This is demonstrated when the project is built with `javac` once and the resulting JAR runs on Linux (CI servers), macOS (developer machines), and Windows equally.

---

## 6. MediTrack-Specific JVM Observations

- **Static blocks** in `Constants`, `Person`, `Doctor`, `Patient` run during the **Initialization phase** of class loading — exactly once per JVM lifetime.
- **`AtomicInteger`** in `IdGenerator` uses CPU-level **CAS (Compare-And-Swap)** instructions, exposing low-level JVM/OS interaction.
- **`Serializable`** entities (`Patient`, `Doctor`, `Appointment`) use the JVM's object serialization mechanism via the Object Streams in `java.io`.
- **Garbage Collection** is triggered when short-lived objects (e.g., intermediate stream results in `DataStore.findWhere()`) become unreachable.