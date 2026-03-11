package com.elsderremapp.remiapp.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String email;
    private String password;
}
