//
// Swiss QR Bill Generator
// Copyright (c) 2017 Manuel Bleichenbacher
// Licensed under MIT License
// https://opensource.org/licenses/MIT
//
package net.codecrete.qrbill.web;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import net.codecrete.qrbill.web.model.BillFormat;
import net.codecrete.qrbill.web.model.QrBill;
import net.codecrete.qrbill.web.model.ValidationMessage;
import net.codecrete.qrbill.web.model.ValidationResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for bill data validation API
 */
@QuarkusTest
@DisplayName("Bill data validation")
class ValidationTests {

    @Test
    void validBill() {
        QrBill bill = SampleData.createBill1();

        var response = given()
            .when()
                .contentType(ContentType.JSON)
                .body(bill)
                .post("/bill/validated")
            .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .extract().as(ValidationResponse.class);

        assertThat(response).isNotNull();
        assertThat(response.getValid()).isTrue();
        assertThat(response.getValidationMessages()).isNull();
        assertThat(response.getValidatedBill()).isNotNull();
        assertThat(response.getValidatedBill()).isEqualTo(bill);
        assertThat(response.getBillID()).isNotNull();
        assertThat(response.getBillID().length()).isGreaterThan(100);
        assertThat(response.getQrCodeText()).isNotNull();
        assertThat(response.getQrCodeText().length()).isGreaterThan(100);
    }

    @Test
    void truncationWarning() {
        QrBill bill = SampleData.createBill1();
        bill.getCreditor().setTown("city56789012345678901234567890123456");

        var response = given()
            .when()
                .contentType(ContentType.JSON)
                .body(bill)
                .post("/bill/validated")
            .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .extract().as(ValidationResponse.class);

        assertThat(response).isNotNull();
        assertThat(response.getValid()).isTrue();
        assertThat(response.getValidationMessages())
                .isNotNull()
                .hasSize(1);
        assertThat(response.getValidationMessages().getFirst()).satisfies(m -> {
            assertThat(m.getType()).isEqualTo(ValidationMessage.TypeEnum.WARNING);
            assertThat(m.getField()).isEqualTo("creditor.town");
            assertThat(m.getMessageKey()).isEqualTo("field_value_clipped");
        });

        bill.getCreditor().setTown("city5678901234567890123456789012345");
        assertThat(response.getValidatedBill()).isEqualTo(bill);

        assertThat(response.getBillID()).isNotNull();
        assertThat(response.getBillID().length()).isGreaterThan(100);
        assertThat(response.getQrCodeText()).isNotNull();
        assertThat(response.getQrCodeText().length()).isGreaterThan(100);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "en | Combined address elements are no longer accepted by banks; use a structured address instead",
            "de | Kombinierte Adressfelder werden von den Banken nicht mehr akzeptiert; verwenden Sie eine strukturierte Adresse",
    })
    void combinedAddressWarning(String language, String expectedMessage) {
        QrBill bill = SampleData.createBill2();

        var response = given()
            .when()
                .header("Accept-Language", language)
                .contentType(ContentType.JSON)
                .body(bill)
                .post("/bill/validated")
            .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .extract().as(ValidationResponse.class);

        assertThat(response.getValid()).isTrue();
        assertThat(response.getBillID()).isNotNull();
        assertThat(response.getValidationMessages()).singleElement().satisfies(m -> {
            assertThat(m.getType()).isEqualTo(ValidationMessage.TypeEnum.WARNING);
            assertThat(m.getField()).isEqualTo("creditor.addressLine2");
            assertThat(m.getMessageKey()).isEqualTo("address_type_combined");
            assertThat(m.getMessage()).isEqualTo(expectedMessage);
        });
    }

    @Test
    void tooLongErrorWithParameter() {
        QrBill bill = SampleData.createBill1();
        bill.setBillInformation("//" + "x".repeat(150));

        var response = given()
            .when()
                .header("Accept-Language", "en")
                .contentType(ContentType.JSON)
                .body(bill)
                .post("/bill/validated")
            .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .extract().as(ValidationResponse.class);

        assertThat(response.getValid()).isFalse();
        assertThat(response.getValidationMessages()).singleElement().satisfies(m -> {
            assertThat(m.getMessageKey()).isEqualTo("field_value_too_long");
            assertThat(m.getMessage()).isEqualTo("The value must not exceed a length of 140 characters");
        });
    }

    private static final String TOO_LONG_EN = "The value must not exceed a length of 140 characters";
    private static final String TOO_LONG_DE = "Der Wert darf eine Länge von 140 Zeichen nicht überschreiten";

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "de-CH                          | " + TOO_LONG_DE,
            "en                             | " + TOO_LONG_EN,
            "fr, de                         | " + TOO_LONG_DE,
            "it                             | " + TOO_LONG_EN,
            "fr-CH, en;q=0.9, de;q=0.8      | " + TOO_LONG_EN,
            "de;q=0.5, en;q=0.9             | " + TOO_LONG_EN,
            "''                             | " + TOO_LONG_EN,
    })
    void messageLanguageFromHeader(String acceptLanguage, String expectedMessage) {
        assertThat(validateTooLongBill(acceptLanguage)).isEqualTo(expectedMessage);
    }

    @Test
    void messageLanguageWithoutHeader() {
        assertThat(validateTooLongBill(null)).isEqualTo(TOO_LONG_EN);
    }

    private String validateTooLongBill(String acceptLanguage) {
        QrBill bill = SampleData.createBill1();
        bill.setBillInformation("//" + "x".repeat(150));

        var request = given();
        if (acceptLanguage != null)
            request.header("Accept-Language", acceptLanguage);

        var response = request
            .when()
                .contentType(ContentType.JSON)
                .body(bill)
                .post("/bill/validated")
            .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .extract().as(ValidationResponse.class);

        return response.getValidationMessages().getFirst().getMessage();
    }

    @Test
    void outputSizeWithHorizontalLine() {
        QrBill bill = SampleData.createBill1();
        bill.getFormat().setOutputSize(BillFormat.OutputSizeEnum.QR_BILL_WITH_HORIZONTAL_LINE);

        var response = given()
            .when()
                .contentType(ContentType.JSON)
                .body(bill)
                .post("/bill/validated")
            .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .extract().as(ValidationResponse.class);

        assertThat(response.getValid()).isTrue();
        assertThat(response.getValidatedBill().getFormat().getOutputSize())
                .isEqualTo(BillFormat.OutputSizeEnum.QR_BILL_WITH_HORIZONTAL_LINE);
    }

    @Test
    void missingCreditorError() {
        QrBill bill = SampleData.createBill1();
        bill.setCreditor(null);

        var response = given()
            .when()
                .contentType(ContentType.JSON)
                .body(bill)
                .post("/bill/validated")
            .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .extract().as(ValidationResponse.class);

        assertThat(response).isNotNull();
        assertThat(response.getValid()).isFalse();
        assertThat(response.getValidationMessages())
                .isNotNull()
                .hasSize(5);

        for (ValidationMessage message : response.getValidationMessages()) {
            assertThat(message.getType()).isEqualTo(ValidationMessage.TypeEnum.ERROR);
            assertThat(message.getField()).startsWith("creditor.");
            assertThat(message.getMessageKey()).isEqualTo("field_value_missing");
        }

        assertThat(response.getBillID()).isNull();
        assertThat(response.getQrCodeText()).isNull();
    }
}
