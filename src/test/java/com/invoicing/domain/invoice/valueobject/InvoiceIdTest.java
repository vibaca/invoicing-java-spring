package com.invoicing.domain.invoice.valueobject;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InvoiceIdTest {
    @Test
    void shouldCreateRandomInvoiceId() {
        InvoiceId id1 = InvoiceId.random();
        InvoiceId id2 = InvoiceId.random();

        assertNotNull(id1);
        assertNotNull(id2);
        assertNotEquals(id1, id2);
    }

    @Test
    void shouldCreateInvoiceIdFromString() {
        String uuid = "550e8400-e29b-41d4-a716-446655440000";
        InvoiceId id = InvoiceId.fromString(uuid);

        assertNotNull(id);
        assertEquals(uuid, id.value());
    }

    @Test
    void shouldThrowExceptionForInvalidUuid() {
        assertThrows(IllegalArgumentException.class, () -> {
            InvoiceId.fromString("invalid-uuid");
        });
    }
}
