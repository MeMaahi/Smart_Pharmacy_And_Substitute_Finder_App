package Pharmacy; // Places this class in the pharmacy package.

public class Account { // Represents one registered Smart Pharmacy user.

    private String name; // Stores the user's full name.
    private String phone; // Stores the user's phone number.
    private final String email; // Stores the user's email, used as the account ID.
    private final String passwordHash; // Stores a hashed password, not the original password.

    public Account(String name, String phone, String email, String passwordHash) {
        this.name = name; // Saves the name passed to the constructor.
        this.phone = phone; // Saves the phone number.
        this.email = email; // Saves the email address.
        this.passwordHash = passwordHash; // Saves the password hash.
    }

    public String getName() { return name; } // Returns the user's name.
    public String getPhone() { return phone; } // Returns the user's phone number.
    public String getEmail() { return email; } // Returns the user's email.
    public String getPasswordHash() { return passwordHash; } // Returns the stored hash.

    public void updateProfile(String name, String phone) {
        this.name = name; // Updates the user's name.
        this.phone = phone; // Updates the user's phone number.
    }
}
