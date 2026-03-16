package com.invoicing.domain.shared.valueobject;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.Objects;
import java.util.UUID;

public abstract class Uuid {
    protected final String value;

    @SuppressFBWarnings(value = "CT_CONSTRUCTOR_THROW", justification = "Validation exceptions in constructor are necessary for value object integrity")
    protected Uuid(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("UUID value cannot be null or empty");
        }
        try {
            UUID.fromString(value);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid UUID format: " + value, e);
        }
        this.value = value;
    }

    public static Uuid random() {
        return new Uuid(UUID.randomUUID().toString()) {};
    }

    public static Uuid fromString(String value) {
        return new Uuid(value) {};
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Uuid uuid = (Uuid) o;
        return Objects.equals(value, uuid.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
