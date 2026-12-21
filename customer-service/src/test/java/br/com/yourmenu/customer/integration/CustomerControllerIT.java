package br.com.yourmenu.customer.integration;

import br.com.yourmenu.customer.dataprovider.database.repository.CustomerRepository;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.parallel.ExecutionMode.SAME_THREAD;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("integration")
@Execution(SAME_THREAD)
class CustomerControllerIT {

    private static final String CUSTOMERS = "/customers";
    private static final String CUSTOMER = CUSTOMERS + "/{id}";
    private static final String FIRST_PHONE = "+5511987654321";
    private static final String SECOND_PHONE = "+5511976543210";
    private static final String BIRTH_DATE = "1990-05-12";

    @LocalServerPort
    private int port;

    @Autowired
    private CustomerRepository repository;

    private RequestSpecification http;

    @BeforeEach
    void prepareScenario() {
        repository.deleteAllInBatch();
        http = new RequestSpecBuilder()
                .setBaseUri("http://127.0.0.1")
                .setPort(port)
                .setContentType(JSON)
                .build();
    }

    @Test
    void shouldCreateReadListSearchPatchAndDeleteCustomer() {
        var customerId = createCustomer("Ana", FIRST_PHONE);
        assertCustomer(customerId, "Ana", "Silva", FIRST_PHONE);

        given(http).get(CUSTOMERS).then().statusCode(200)
                .body("$", hasSize(1))
                .body("[0].customerId", equalTo(customerId));
        given(http).queryParam("name", "nA").get(CUSTOMERS + "/findByName").then().statusCode(200)
                .body("$", hasSize(1))
                .body("[0].customerId", equalTo(customerId))
                .body("[0].firstName", equalTo("Ana"));
        given(http).queryParam("name", "Zélia").get(CUSTOMERS + "/findByName").then().statusCode(200)
                .body("$", empty());

        given(http).body(Map.of("lastName", "Souza")).patch(CUSTOMER, customerId).then().statusCode(200)
                .body("customerId", equalTo(customerId))
                .body("firstName", equalTo("Ana"))
                .body("lastName", equalTo("Souza"))
                .body("phone", equalTo(FIRST_PHONE))
                .body("dateOfBirth", equalTo(BIRTH_DATE));
        assertCustomer(customerId, "Ana", "Souza", FIRST_PHONE);

        given(http).delete(CUSTOMER, customerId).then().statusCode(204).body(equalTo(""));
        given(http).get(CUSTOMER, customerId).then().statusCode(404).body("status", equalTo(404));
        assertCustomerListSize(0);
    }

    @Test
    void shouldRejectMissingRequiredFieldsWithoutCreatingCustomer() {
        given(http).body(Map.of("phone", FIRST_PHONE)).post(CUSTOMERS).then().statusCode(400)
                .body("status", equalTo(400))
                .body("fieldsError.field", hasItem("firstName"))
                .body("fieldsError.field", hasItem("lastName"))
                .body("fieldsError.field", hasItem("dateOfBirth"));
        assertCustomerListSize(0);
    }

    @Test
    void shouldRejectInvalidPhoneOnCreateAndPatch() {
        given(http).body(customerRequest("Ana", "123")).post(CUSTOMERS).then().statusCode(400)
                .body("status", equalTo(400))
                .body("fieldsError.field", hasItem("phone"));
        assertCustomerListSize(0);

        var customerId = createCustomer("Ana", FIRST_PHONE);
        given(http).body(Map.of("phone", "123", "lastName", "Souza")).patch(CUSTOMER, customerId)
                .then().statusCode(400)
                .body("status", equalTo(400))
                .body("fieldsError.field", hasItem("phone"));
        assertCustomer(customerId, "Ana", "Silva", FIRST_PHONE);
    }

    @Test
    void shouldRejectDuplicatePhoneOnCreateAndKeepOriginalCustomer() {
        var customerId = createCustomer("Ana", FIRST_PHONE);

        given(http).body(customerRequest("Luís", FIRST_PHONE)).post(CUSTOMERS).then().statusCode(400)
                .body("status", equalTo(400));
        assertCustomer(customerId, "Ana", "Silva", FIRST_PHONE);
        assertCustomerListSize(1);
    }

    @Test
    void shouldRejectDuplicatePhoneOnPatchAndKeepBothCustomers() {
        var firstId = createCustomer("Ana", FIRST_PHONE);
        var secondId = createCustomer("Luís", SECOND_PHONE);

        given(http).body(Map.of("phone", FIRST_PHONE, "lastName", "Souza")).patch(CUSTOMER, secondId)
                .then().statusCode(400)
                .body("status", equalTo(400));
        assertCustomer(firstId, "Ana", "Silva", FIRST_PHONE);
        assertCustomer(secondId, "Luís", "Silva", SECOND_PHONE);
        assertCustomerListSize(2);
    }

    @Test
    void shouldReturnNotFoundForUnknownCustomerWithoutChangingExistingCustomer() {
        var customerId = createCustomer("Ana", FIRST_PHONE);
        var missingId = "b3be13ff-2133-4bfc-8013-987ef6ef0d41";

        given(http).get(CUSTOMER, missingId).then().statusCode(404).body("status", equalTo(404));
        given(http).body(Map.of("lastName", "Souza")).patch(CUSTOMER, missingId)
                .then().statusCode(404).body("status", equalTo(404));
        assertCustomer(customerId, "Ana", "Silva", FIRST_PHONE);
        assertCustomerListSize(1);
        given(http).delete(CUSTOMER, missingId).then().statusCode(404).body("status", equalTo(404));
        assertCustomer(customerId, "Ana", "Silva", FIRST_PHONE);
        assertCustomerListSize(1);
    }

    private String createCustomer(String firstName, String phone) {
        String id = given(http).body(customerRequest(firstName, phone)).post(CUSTOMERS).then().statusCode(201)
                .body("customerId", notNullValue())
                .body("firstName", equalTo(firstName))
                .body("lastName", equalTo("Silva"))
                .body("phone", equalTo(phone))
                .body("dateOfBirth", equalTo(BIRTH_DATE))
                .extract().path("customerId");
        return UUID.fromString(id).toString();
    }

    private Map<String, String> customerRequest(String firstName, String phone) {
        return Map.of("firstName", firstName, "lastName", "Silva", "phone", phone, "dateOfBirth", BIRTH_DATE);
    }

    private void assertCustomer(String id, String firstName, String lastName, String phone) {
        given(http).get(CUSTOMER, id).then().statusCode(200)
                .body("customerId", equalTo(id))
                .body("firstName", equalTo(firstName))
                .body("lastName", equalTo(lastName))
                .body("phone", equalTo(phone))
                .body("dateOfBirth", equalTo(BIRTH_DATE));
    }

    private void assertCustomerListSize(int count) {
        given(http).get(CUSTOMERS).then().statusCode(200).body("$", hasSize(count));
    }
}
