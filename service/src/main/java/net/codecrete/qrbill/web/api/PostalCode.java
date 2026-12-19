//
// Swiss QR Bill Generator
// Copyright (c) 2018 Manuel Bleichenbacher
// Licensed under MIT License
// https://opensource.org/licenses/MIT
//
package net.codecrete.qrbill.web.api;

import io.quarkus.runtime.annotations.RegisterForReflection;

/**
 * Postal code suggestion returned by the API.
 *
 * @param postalCode the postal code
 * @param town       the town name
 */
@RegisterForReflection
public record PostalCode(String postalCode, String town) {
}
