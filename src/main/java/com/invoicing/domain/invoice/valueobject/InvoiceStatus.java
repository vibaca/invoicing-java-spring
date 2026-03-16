package com.invoicing.domain.invoice.valueobject;

import java.util.Objects;

public final class InvoiceStatus {
    private static final String DRAFT = "draft";
    private static final String ISSUED = "issued";
    private static final String PAID = "paid";
    private static final String CANCELLED = "cancelled";

    private final String value;

    private InvoiceStatus(String value) {
        this.value = value;
    }

    public static InvoiceStatus draft() {
        return new InvoiceStatus(DRAFT);
    }

    public static InvoiceStatus issued() {
        return new InvoiceStatus(ISSUED);
    }

    public static InvoiceStatus paid() {
        return new InvoiceStatus(PAID);
    }

    public static InvoiceStatus cancelled() {
        return new InvoiceStatus(CANCELLED);
    }

    public boolean isDraft() {
        return DRAFT.equals(value);
    }

    public boolean isIssued() {
        return ISSUED.equals(value);
    }

    public boolean isPaid() {
        return PAID.equals(value);
    }

    public boolean isCancelled() {
        return CANCELLED.equals(value);
    }

    public String value() {
        return value;
    }

    public boolean equals(InvoiceStatus other) {
        return Objects.equals(this.value, other.value);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        InvoiceStatus that = (InvoiceStatus) o;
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
