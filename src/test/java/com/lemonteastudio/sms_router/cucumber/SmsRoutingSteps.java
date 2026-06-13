package com.lemonteastudio.sms_router.cucumber;

import com.lemonteastudio.sms_router.dto.SendMessageRequest;
import com.lemonteastudio.sms_router.model.MessageFormat;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

import static org.junit.jupiter.api.Assertions.*;

public class SmsRoutingSteps {

    /*
        RestTemplate makes HTTP calls to the running app
        LocalServerPort gives us the random port Spring started on
    */
    @LocalServerPort
    private int port;

    private final RestTemplate restTemplate = new RestTemplate();

    /*
        Shared state between steps in the same scenario
    */
    private ResponseEntity<String> lastResponse;
    private String lastMessageId;

    private String baseUrl() {
        return "http://localhost:" + port;
    }

    private SendMessageRequest buildRequest(String destinationNumber, String content) {
        SendMessageRequest request = new SendMessageRequest();
        request.setDestinationNumber(destinationNumber);
        request.setContent(content);
        request.setFormat(MessageFormat.SMS);
        return request;
    }

    /*
        Given steps — setup preconditions
    */

    @Given("the number {string} is opted out")
    public void theNumberIsOptedOut(String phoneNumber) {
        URI uri = UriComponentsBuilder.fromUriString(baseUrl() + "/optout/{phoneNumber}")
                .buildAndExpand(phoneNumber)
                .toUri();
        restTemplate.postForEntity(uri, null, String.class);
    }

    @Given("I have sent a message to {string} with content {string}")
    public void iHaveSentAMessage(String phoneNumber, String content) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<SendMessageRequest> entity = new HttpEntity<>(buildRequest(phoneNumber, content), headers);
        ResponseEntity<String> response = restTemplate.exchange(baseUrl() + "/messages", HttpMethod.POST, entity, String.class);
        // extract the id from the response body e.g. {"id":"...","status":"..."}
        String body = response.getBody();
        lastMessageId = body.split("\"id\":\"")[1].split("\"")[0];
    }

    /*
        When steps — actions
    */

    @When("I send a message to {string} with content {string}")
    public void iSendAMessage(String phoneNumber, String content) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<SendMessageRequest> entity = new HttpEntity<>(buildRequest(phoneNumber, content), headers);
            lastResponse = restTemplate.exchange(baseUrl() + "/messages", HttpMethod.POST, entity, String.class);
        } catch (HttpClientErrorException e) {
            // capture 4xx responses so we can assert on the status code
            lastResponse = ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        }
    }

    @When("I send a message to {string} with an unsupported format")
    public void iSendAMessageWithUnsupportedFormat(String phoneNumber) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            // send raw JSON so we can pass a format value Jackson can't deserialize
            String body = "{\"destination_number\": \"" + phoneNumber + "\", \"content\": \"Hello world\", \"format\": \"MMS\"}";
            HttpEntity<String> entity = new HttpEntity<>(body, headers);
            lastResponse = restTemplate.exchange(baseUrl() + "/messages", HttpMethod.POST, entity, String.class);
        } catch (HttpClientErrorException e) {
            lastResponse = ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        }
    }

    @When("I send a message to {string} with no content")
    public void iSendAMessageWithNoContent(String phoneNumber) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            SendMessageRequest request = new SendMessageRequest();
            request.setDestinationNumber(phoneNumber);
            request.setFormat(MessageFormat.SMS);
            // content intentionally omitted
            HttpEntity<SendMessageRequest> entity = new HttpEntity<>(request, headers);
            lastResponse = restTemplate.exchange(baseUrl() + "/messages", HttpMethod.POST, entity, String.class);
        } catch (HttpClientErrorException e) {
            lastResponse = ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        }
    }

    @When("I get the status of that message")
    public void iGetTheStatusOfThatMessage() {
        lastResponse = restTemplate.getForEntity(baseUrl() + "/messages/" + lastMessageId, String.class);
    }

    @When("I get the status of message {string}")
    public void iGetTheStatusOfMessage(String id) {
        try {
            lastResponse = restTemplate.getForEntity(baseUrl() + "/messages/" + id, String.class);
        } catch (HttpClientErrorException e) {
            lastResponse = ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        }
    }

    @When("I opt out the number {string}")
    public void iOptOutTheNumber(String phoneNumber) {
        try {
            URI uri = UriComponentsBuilder.fromUriString(baseUrl() + "/optout/{phoneNumber}")
                    .buildAndExpand(phoneNumber)
                    .toUri();
            lastResponse = restTemplate.postForEntity(uri, null, String.class);
        } catch (HttpClientErrorException e) {
            lastResponse = ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        }
    }

    /*
        Then steps — assertions
    */

    @Then("the response status should be {int}")
    public void theResponseStatusShouldBe(int expectedStatus) {
        assertEquals(expectedStatus, lastResponse.getStatusCode().value());
    }

    @Then("the message status should be {string}")
    public void theMessageStatusShouldBe(String expectedStatus) {
        assertTrue(lastResponse.getBody().contains(expectedStatus));
    }

    @Then("the opt-out result should be {string}")
    public void theOptOutResultShouldBe(String expectedResult) {
        assertTrue(lastResponse.getBody().contains(expectedResult));
    }
}
