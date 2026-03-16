package com.invoicing.domain.invoice.valueobject;

import java.util.Objects;

public final class InvoiceNumber {
    private final String value;

    private InvoiceNumber(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Invoice number cannot be empty");
        }
        this.value = value.trim();
    }

    public static InvoiceNumber fromString(String value) {
        return new InvoiceNumber(value);
    }

    public String value() {
        return value;
    }

    public boolean equals(InvoiceNumber other) {
        return Objects.equals(this.value, other.value);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        InvoiceNumber that = (InvoiceNumber) o;
        return Objects.equals(value, that.value);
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
