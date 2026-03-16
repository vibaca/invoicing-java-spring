package com.invoicing.domain.invoice.valueobject;

import com.invoicing.domain.shared.valueobject.Uuid;
import java.util.UUID;

public final class InvoiceId extends Uuid {
    private InvoiceId(String value) {
        super(value);
    }

    public static InvoiceId random() {
        return new InvoiceId(UUID.randomUUID().toString());
    }

    public static InvoiceId fromString(String value) {
        return new InvoiceId(value);
    }
}
