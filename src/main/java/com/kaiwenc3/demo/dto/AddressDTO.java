package com.kaiwenc3.demo.dto;

import lombok.Data;

@Data
public class AddressDTO {

    private String street;
    private String city;
    private String state;
    private String country;
    private String zipCode;

}
