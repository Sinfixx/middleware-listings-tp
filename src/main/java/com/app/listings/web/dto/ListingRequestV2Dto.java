package com.app.listings.web.dto;

import jakarta.validation.constraints.Size;

/**
 * V2 REQUEST (input) DTO: the V1 fields plus the V2 ones, all optional.
 */
public class ListingRequestV2Dto extends ListingRequestDto {

    private Boolean negotiable;

    @Size(max = 255, message = "streetAddress must be 255 characters or fewer")
    private String streetAddress;

    @Size(max = 100, message = "city must be 100 characters or fewer")
    private String city;

    @Size(max = 20, message = "postalCode must be 20 characters or fewer")
    private String postalCode;

    @Size(max = 100, message = "country must be 100 characters or fewer")
    private String country;

    private Double latitude;
    private Double longitude;

    protected ListingRequestV2Dto() {
    }

    public Boolean getNegotiable() {
        return negotiable;
    }

    public String getStreetAddress() {
        return streetAddress;
    }

    public String getCity() {
        return city;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public String getCountry() {
        return country;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }
}
