package hotelhub.model;

import java.util.List;

public final class Guest {
    public static final String REGULAR = "REGULAR";
    public static final String SILVER = "SILVER";
    public static final String GOLD = "GOLD";

    private static final List<String> MEMBERSHIPS = List.of(REGULAR, SILVER, GOLD);

    private final String name;
    private final Email email;
    private final String phone;
    private final String membership;

    public Guest(String name, Email email, String phone, String membership) {
        if (name == null || name.isBlank() || email == null) {
            throw new DomainException("Guest name and email are required.");
        }
        if (membership == null || !MEMBERSHIPS.contains(membership)) {
            throw new DomainException("Membership must be REGULAR, SILVER or GOLD.");
        }
        if (phone == null || phone.isBlank()) {
            phone = "";
        }

        this.name = name;
        this.email = email;
        this.phone = phone;
        this.membership = membership;
    }

    public String name() {
        return name;
    }

    public Email email() {
        return email;
    }

    public String phone() {
        return phone;
    }

    public String membership() {
        return membership;
    }
}
