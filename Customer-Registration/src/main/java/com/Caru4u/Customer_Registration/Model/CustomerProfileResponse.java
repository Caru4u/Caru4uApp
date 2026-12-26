
package com.Caru4u.Customer_Registration.Model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomerProfileResponse {

    private Long customerId;

    private String firstname;

    private String lastname;

    private String fullName;

    private String mobileNumber;

    private String mailid;

    private Long apartmentOrVillaId;

    private String apartmentOrVillaName;

    private String blockOrCrossName;

    private String plotNumber;
}
