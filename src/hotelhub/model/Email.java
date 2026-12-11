package hotelhub.model;

import java.util.regex.Pattern;

public final class Email {
    private final String address;

    public Email(String address) {
        if (address == null || !FORMAT.matcher(address).matches()) {
            throw new DomainException("Invalid email.");
        }
        this.address = address;
    }

    public String address() {
        return address;
    }

    @Override
    public boolean equals(Object other) {
        if (other == null || other.getClass() != Email.class) {
            return false;
        }
        Email value = (Email) other;
        return address.equals(value.address);
    }

    @Override
    public int hashCode() {
        return address.hashCode();
    }

    private static final Pattern FORMAT =
            Pattern.compile("[^\\s@]+@[^\\s@.]+(?:\\.[^\\s@.]+)+");



    @Override public String toString() {
        return address;
    }
}
