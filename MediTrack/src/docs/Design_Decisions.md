# Design Decisions — MediTrack

## 1. Package as `interfaces` instead of `interface`

Java reserves `interface` as a keyword. The package is named `interfaces` to hold `Searchable<T>` and `Payable`.

---

## 2. Singleton — Eager + Lazy (IdGenerator)

`IdGenerator` demonstrates **both** singleton patterns:
- **Eager**: `private static final IdGenerator INSTANCE = new IdGenerator();` — created when class loads.
- **Lazy (Holder pattern)**: Thread-safe lazy initialization via a nested static class `LazyHolder`. Preferred over double-checked locking for clarity.

`AtomicInteger` is used for thread-safe counter increments without `synchronized` overhead.

---

## 3. Strategy Pattern — Billing

`Bill.BillingStrategy` is an inner interface. Three implementations are provided as static inner classes:
- `StandardBilling` — no discount
- `InsuranceBilling(rate)` — parameterized discount
- `SeniorCitizenBilling` — fixed 15% discount

This avoids conditional billing logic in `AppointmentService` and makes adding new strategies trivial.

---

## 4. Observer Pattern — Appointment Notifications

`AppointmentService.AppointmentObserver` interface + `ConsoleNotifier` default implementation. Services fire `notifyCreated`, `notifyCancelled`, `notifyCompleted` events. Additional observers (e.g. email, SMS) can be registered without modifying core logic.

---

## 5. Deep Clone in Patient and Doctor

Both `Patient` and `Doctor` hold `List<String>` of appointment IDs. A shallow `super.clone()` would share the list reference between original and clone, causing unexpected mutations. Deep copy is done by constructing a `new ArrayList<>(originalList)`.

`Appointment.clone()` re-constructs `LocalDateTime` from date/time parts to show awareness of reference semantics, even though `LocalDateTime` is already immutable.

---

## 6. Immutable BillSummary

`BillSummary` uses:
- `final class` — cannot be subclassed
- All `final` fields — assigned only in constructor
- No setters
- `LocalDateTime generatedAt` captured at construction time (snapshot)

This guarantees thread-safety without synchronization, suitable for financial records.

---

## 7. Generic DataStore<T>

A single `DataStore<T>` backed by `LinkedHashMap<String, T>` serves all entity types. `findWhere(Predicate<T>)` uses Java 8 streams internally. The class implements `Iterable<T>` for for-each loop support. This avoids code duplication across Patient/Doctor/Appointment storage.

---

## 8. Enums for Specialization and AppointmentStatus

Using enums instead of `String` constants prevents typos, enables `switch` expressions, allows attaching data (fee, display name) to each constant, and integrates with CSV serialization via `.name()` / `valueOf()`.

---

## 9. Validator as Static Utility

All input validation is centralized in `Validator` using regex patterns. Services delegate validation here before creating entities. This separates concerns and makes validation rules easy to modify in one place.

---

## 10. CSV Format Choice

Plain CSV with `String.split(",", -1)` is used per the project spec. Commas within values are escaped to semicolons (`escape()` in CSVUtil). A production system would use a proper CSV library (Apache Commons CSV) or JSON/database storage, but CSV keeps dependencies to zero.