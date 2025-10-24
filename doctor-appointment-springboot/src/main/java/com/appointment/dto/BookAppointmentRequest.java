package com.appointment.dto;

import lombok.Data;

@Data
public class BookAppointmentRequest {
    private String docId;
    private String slotDate;
    private String slotTime;
}
