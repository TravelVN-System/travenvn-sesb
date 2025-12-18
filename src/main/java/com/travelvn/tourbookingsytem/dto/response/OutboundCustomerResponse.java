package com.travelvn.tourbookingsytem.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.travelvn.tourbookingsytem.dto.response.lite.UserAccountResponseLite;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonNaming(PropertyNamingStrategy.SnakeCaseStrategy.class)
public class OutboundCustomerResponse{
    String id;
    String email;
    boolean verifiedEmail;
    String name;
    String givenName;
    String familyName;
    String picture;
    String locale;

//    String nationality;
//    String passport;
//    String note;
//
//    @JsonProperty
//    UserAccountResponseLite userAccount;

//    Set<Booking> bookingSet = new HashSet<>();
//
//    Set<CompanionCustomer> companionCustomerSet = new HashSet<>();
//
//    Set<TourRating> tourRatingSet = new HashSet<>();

}
