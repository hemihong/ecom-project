package org.ecom.productcatalog.auth.dto;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class ForgotPasswordRequest {
    private String email;
}
