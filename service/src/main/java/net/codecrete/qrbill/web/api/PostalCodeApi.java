//
// Swiss QR Bill Generator
// Copyright (c) 2018 Manuel Bleichenbacher
// Licensed under MIT License
// https://opensource.org/licenses/MIT
//
package net.codecrete.qrbill.web.api;

import jakarta.ws.rs.*;

import java.util.List;

@Path(value = "/postal-codes")
public class PostalCodeApi {

    private final PostalCodeData postalCodeData;

    public PostalCodeApi(PostalCodeData postalCodeData) {
        this.postalCodeData = postalCodeData;
    }

    @GET
    @Path("/suggest")
    @Produces({"application/json"})
    public List<PostalCode> suggestPostalCodes(@QueryParam("country") String country,
                                               @QueryParam("substring") String substring) {
        return postalCodeData.suggestPostalCodes(country, substring).stream()
                .map(pc -> new PostalCode(pc.code(), pc.town()))
                .toList();
    }
}
