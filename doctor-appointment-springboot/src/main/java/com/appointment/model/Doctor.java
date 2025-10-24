package com.appointment.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.HashMap;
import java.util.Map;

@Data
@Document(collection = "doctors")
public class Doctor {
    @Id
    private String id;
    
    private String name;
    
    @Indexed(unique = true)
    private String email;
    
    private String password;
    
    private String image;
    
    private String speciality;
    
    private String degree;
    
    private String experience;
    
    private String about;
    
    private Boolean available = true;
    
    private Integer fees;
    
    private Map<String, Object> slots_booked = new HashMap<>();
    
    private Address address;
    
    private Long date;
}
