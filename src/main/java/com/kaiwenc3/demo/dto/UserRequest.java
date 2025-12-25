package com.kaiwenc3.demo.dto;

import com.kaiwenc3.demo.entity.UserRole;
import lombok.Data;

@Data
public class UserRequest {
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private AddressDTO address;
}
