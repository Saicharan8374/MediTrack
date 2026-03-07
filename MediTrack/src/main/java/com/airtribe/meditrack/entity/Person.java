package main.java.com.airtribe.meditrack.entity;

import java.io.Serializable;

/**
 * Abstract base class for all persons in the system.
 * Demonstrates encapsulation, abstraction, and inheritance base.
 */
public abstract class Person implements Serializable {

    private static final long serialVersionUID = 1L;

    // Static counter to track total Person objects created
    private static int totalPersonsCreated = 0;

    // Static initializer block
    static {
        System.out.println("[Person] Entity class loaded.");
    }

    // Private (encapsulated) fields
    private String id;
    private String name;
    private int age;
    private String email;
    private String phone;

    /**
     * Constructor chaining via this().
     */
    public Person(String id, String name, int age, String email, String phone) {
        this.id    = id;
        this.name  = name;
        this.age   = age;
        this.email = email;
        this.phone = phone;
        totalPersonsCreated++;
    }

    // Getters & Setters (encapsulation)
    public String getId()    { return id; }
    public String getName()  { return name; }
    public int    getAge()   { return age; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }

    public void setName(String name)   { this.name  = name; }
    public void setAge(int age)        { this.age   = age; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }

    public static int getTotalPersonsCreated() { return totalPersonsCreated; }

    /**
     * Abstract method — subclasses must provide role display.
     */
    public abstract String getRole();

    /**
     * Abstract billing hook — overridden in Doctor/Patient.
     */
    public abstract double generateBill();

    @Override
    public String toString() {
        return String.format("[%s] ID: %s | Name: %s | Age: %d | Email: %s | Phone: %s",
                getRole(), id, name, age, email, phone);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Person)) return false;
        Person p = (Person) o;
        return id != null && id.equals(p.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}
