package com.appointment.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "appointments")
public class Appointment {
    @Id
    private String id;
    
    private String userId;
    
    private String docId;
    
    private String slotDate;
    
    private String slotTime;
    
    private Object userData;
    
    private Object docData;
    
    private Integer amount;
    
    private Long date;
    
    private Boolean cancelled = false;
    
    private Boolean payment = false;
    
    private Boolean isCompleted = false;
}
