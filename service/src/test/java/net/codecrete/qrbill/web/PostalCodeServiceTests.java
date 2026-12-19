//
// Swiss QR Bill Generator
// Copyright (c) 2018 Manuel Bleichenbacher
// Licensed under MIT License
// https://opensource.org/licenses/MIT
//
package net.codecrete.qrbill.web;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import net.codecrete.qrbill.web.api.PostalCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit test for postal code lookup API
 */
@QuarkusTest
@DisplayName("Postal code lookup service")
class PostalCodeServiceTests {

    @Test
    void singleMatch() {
        var postalCodes = suggest("CH", "8302");

        assertThat(postalCodes)
                .isNotNull()
                .hasSize(1);
        assertThat(postalCodes[0].postalCode()).isEqualTo("8302");
        assertThat(postalCodes[0].town()).isEqualTo("Kloten");
    }

    @Test
    void multipleNumericMatches() {
        var postalCodes = suggest("CH", "1475");

        assertThat(postalCodes)
                .isNotNull()
                .hasSize(3);

        for (var pc : postalCodes) {
            assertThat(pc.postalCode()).isEqualTo("1475");
            assertThat(pc.town()).isNotNull();
        }
    }

    @Test
    void noMatchOutsideSwitzerland() {
        var postalCodes = suggest("FR", "123");

        assertThat(postalCodes)
                .isNotNull()
                .isEmpty();
    }

    @Test
    void getZurichSubstring() {
        var postalCodes = suggest("", "Züri");

        assertThat(postalCodes)
                .isNotNull()
                .hasSize(20);

        for (var pc : postalCodes) {
            assertThat(pc.town()).isEqualTo("Zürich");
            assertThat(pc.postalCode()).isNotNull();
            int postalCode = Integer.parseInt(pc.postalCode());
            assertThat(postalCode).isBetween(8000, 8099);
        }
    }

    private static PostalCode[] suggest(String country, String substring) {
        return given()
            .when()
                .queryParam("country", country)
                .queryParam("substring", substring)
                .get("/postal-codes/suggest")
            .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .extract().as(PostalCode[].class);
    }
}
