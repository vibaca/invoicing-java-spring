package com.invoicing.cucumber;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.invoicing.application.command.AddInvoiceItemCommand;
import com.invoicing.application.command.CreateInvoiceCommand;
import com.invoicing.application.command.IssueInvoiceCommand;
import com.invoicing.application.command.RemoveInvoiceItemCommand;
import com.invoicing.application.command.UpdateInvoiceItemQuantityCommand;
import com.invoicing.application.command.handler.AddInvoiceItemCommandHandler;
import com.invoicing.application.command.handler.CreateInvoiceCommandHandler;
import com.invoicing.application.command.handler.IssueInvoiceCommandHandler;
import com.invoicing.application.command.handler.RemoveInvoiceItemCommandHandler;
import com.invoicing.application.command.handler.UpdateInvoiceItemQuantityCommandHandler;
import com.invoicing.application.query.GetInvoiceQuery;
import com.invoicing.application.query.handler.GetInvoiceQueryHandler;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@CucumberContextConfiguration
@SpringBootTest
@ActiveProfiles("test")
public class InvoiceStepDefinitions {
    @Autowired
    private CreateInvoiceCommandHandler createInvoiceCommandHandler;

    @Autowired
    private AddInvoiceItemCommandHandler addInvoiceItemCommandHandler;

    @Autowired
    private IssueInvoiceCommandHandler issueInvoiceCommandHandler;

    @Autowired
    private RemoveInvoiceItemCommandHandler removeInvoiceItemCommandHandler;

    @Autowired
    private UpdateInvoiceItemQuantityCommandHandler updateInvoiceItemQuantityCommandHandler;

    @Autowired
    private GetInvoiceQueryHandler getInvoiceQueryHandler;

    private String invoiceId;
    private String invoiceNumber;
    private Exception lastException;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Given("I have created an invoice with number {string}")
    public void iHaveCreatedAnInvoiceWithNumber(String number) {
        invoiceNumber = number + "-" + System.currentTimeMillis();
        CreateInvoiceCommand command = new CreateInvoiceCommand(
                invoiceNumber,
                "550e8400-e29b-41d4-a716-446655440000",
                LocalDate.now(),
                LocalDate.now().plusDays(30)
        );
        invoiceId = createInvoiceCommandHandler.handle(command);
        assertNotNull(invoiceId);
    }

    @When("I send a POST request to {string} with body:")
    public void iSendAPostRequestToWithBody(String endpoint, String body) {
        try {
            Map<String, Object> data = objectMapper.readValue(body, Map.class);
            
            if (endpoint.contains("/items")) {
                AddInvoiceItemCommand command = new AddInvoiceItemCommand(
                        invoiceId,
                        (String) data.get("productId"),
                        (String) data.get("description"),
                        ((Number) data.get("quantity")).intValue(),
                        BigDecimal.valueOf(((Number) data.get("unitPrice")).doubleValue())
                );
                addInvoiceItemCommandHandler.handle(command);
            } else if (endpoint.contains("/issue")) {
                issueInvoiceCommandHandler.handle(new IssueInvoiceCommand(invoiceId));
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to process request: " + e.getMessage(), e);
        }
    }

    @When("I send a DELETE request to {string}")
    public void iSendADeleteRequestTo(String endpoint) {
        try {
            if (endpoint.contains("/items/")) {
                String[] parts = endpoint.split("/items/");
                int itemIndex = Integer.parseInt(parts[1]);
                removeInvoiceItemCommandHandler.handle(new RemoveInvoiceItemCommand(invoiceId, itemIndex));
            }
        } catch (Exception e) {
            lastException = e;
            throw new RuntimeException("Failed to process DELETE request: " + e.getMessage(), e);
        }
    }

    @When("I try to send a DELETE request to {string}")
    public void iTryToSendADeleteRequestTo(String endpoint) {
        try {
            if (endpoint.contains("/items/")) {
                String[] parts = endpoint.split("/items/");
                int itemIndex = Integer.parseInt(parts[1]);
                removeInvoiceItemCommandHandler.handle(new RemoveInvoiceItemCommand(invoiceId, itemIndex));
                lastException = null;
            }
        } catch (Exception e) {
            lastException = e;
        }
    }

    @When("I send a PATCH request to {string} with body:")
    public void iSendAPatchRequestToWithBody(String endpoint, String body) {
        try {
            Map<String, Object> data = objectMapper.readValue(body, Map.class);
            if (endpoint.contains("/items/")) {
                String[] parts = endpoint.split("/items/");
                int itemIndex = Integer.parseInt(parts[1].trim());
                int quantity = ((Number) data.get("quantity")).intValue();
                updateInvoiceItemQuantityCommandHandler.handle(
                        new UpdateInvoiceItemQuantityCommand(invoiceId, itemIndex, quantity)
                );
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to process PATCH request: " + e.getMessage(), e);
        }
    }

    @When("I try to send a PATCH request to {string} with body:")
    public void iTryToSendAPatchRequestToWithBody(String endpoint, String body) {
        try {
            Map<String, Object> data = objectMapper.readValue(body, Map.class);
            if (endpoint.contains("/items/")) {
                String[] parts = endpoint.split("/items/");
                int itemIndex = Integer.parseInt(parts[1].trim());
                int quantity = ((Number) data.get("quantity")).intValue();
                updateInvoiceItemQuantityCommandHandler.handle(
                        new UpdateInvoiceItemQuantityCommand(invoiceId, itemIndex, quantity)
                );
                lastException = null;
            }
        } catch (Exception e) {
            lastException = e;
        }
    }

    @When("I send a GET request to {string}")
    public void iSendAGetRequestTo(String endpoint) {
        // This step is mainly for documentation
        // The actual retrieval happens in the "Then" steps
    }

    @Then("the invoice should exist")
    public void theInvoiceShouldExist() {
        assertNotNull(invoiceId);
        var invoice = getInvoiceQueryHandler.handle(new GetInvoiceQuery(invoiceId));
        assertNotNull(invoice);
    }

    @Then("the invoice should have number {string}")
    public void theInvoiceShouldHaveNumber(String expectedNumber) {
        var invoice = getInvoiceQueryHandler.handle(new GetInvoiceQuery(invoiceId));
        assertNotNull(invoice);
        assertTrue(invoice.number().contains(expectedNumber));
    }

    @Then("the invoice should be issued")
    public void theInvoiceShouldBeIssued() {
        var invoice = getInvoiceQueryHandler.handle(new GetInvoiceQuery(invoiceId));
        assertNotNull(invoice);
        assertEquals("issued", invoice.status());
    }

    @Then("the invoice should have {int} item")
    public void theInvoiceShouldHaveItem(int expectedItemCount) {
        var invoice = getInvoiceQueryHandler.handle(new GetInvoiceQuery(invoiceId));
        assertNotNull(invoice);
        assertEquals(expectedItemCount, invoice.items().size());
    }

    @Then("the invoice item at index {int} should have quantity {int}")
    public void theInvoiceItemAtIndexShouldHaveQuantity(int index, int expectedQuantity) {
        var invoice = getInvoiceQueryHandler.handle(new GetInvoiceQuery(invoiceId));
        assertNotNull(invoice);
        assertTrue(index >= 0 && index < invoice.items().size(), "Item index out of bounds");
        assertEquals(expectedQuantity, invoice.items().get(index).quantity());
    }

    @Then("the invoice total amount should be {double}")
    public void theInvoiceTotalAmountShouldBe(double expectedAmount) {
        var invoice = getInvoiceQueryHandler.handle(new GetInvoiceQuery(invoiceId));
        assertNotNull(invoice);
        assertEquals(expectedAmount, invoice.totalAmount().doubleValue(), 0.001);
    }

    @Then("the request should fail with error {string}")
    public void theRequestShouldFailWithError(String expectedError) {
        assertNotNull(lastException, "Expected an exception but none was thrown");
        assertTrue(lastException.getMessage().contains(expectedError),
                "Expected error message to contain: " + expectedError + " but got: " + lastException.getMessage());
    }
}
