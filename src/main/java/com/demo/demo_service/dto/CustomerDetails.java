package com.demo.demo_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerDetails {
    private String name;
    private String phone;
    private String email;
    private  String  village;
    private String distict;
    private String state;
}
