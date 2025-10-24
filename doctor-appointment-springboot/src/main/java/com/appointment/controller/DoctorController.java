package com.appointment.controller;

import com.appointment.dto.*;
import com.appointment.model.Address;
import com.appointment.service.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/doctor")
public class DoctorController {
    
    @Autowired
    private DoctorService doctorService;
    
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> loginDoctor(@RequestBody LoginRequest request) {
        Map<String, Object> response = doctorService.loginDoctor(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/appointments")
    public ResponseEntity<Map<String, Object>> getAppointments(@RequestHeader("dtoken") String dtoken) {
        Map<String, Object> response = doctorService.getAppointments(dtoken);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/cancel-appointment")
    public ResponseEntity<Map<String, Object>> cancelAppointment(
            @RequestHeader("dtoken") String dtoken,
            @RequestBody Map<String, String> request) {
        
        Map<String, Object> response = doctorService.cancelAppointment(dtoken, request.get("appointmentId"));
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/complete-appointment")
    public ResponseEntity<Map<String, Object>> completeAppointment(
            @RequestHeader("dtoken") String dtoken,
            @RequestBody Map<String, String> request) {
        
        Map<String, Object> response = doctorService.completeAppointment(dtoken, request.get("appointmentId"));
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> getDoctorsList() {
        Map<String, Object> response = doctorService.getDoctorsList();
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/change-availability")
    public ResponseEntity<Map<String, Object>> changeAvailability(@RequestHeader("dtoken") String dtoken) {
        Map<String, Object> response = doctorService.changeAvailability(dtoken);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getDoctorProfile(@RequestHeader("dtoken") String dtoken) {
        Map<String, Object> response = doctorService.getDoctorProfile(dtoken);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/update-profile")
    public ResponseEntity<Map<String, Object>> updateDoctorProfile(
            @RequestHeader("dtoken") String dtoken,
            @RequestBody Map<String, Object> request) {
        
        Integer fees = request.get("fees") != null ? (Integer) request.get("fees") : null;
        Address address = request.get("address") != null ? 
            convertToAddress((Map<String, String>) request.get("address")) : null;
        Boolean available = request.get("available") != null ? (Boolean) request.get("available") : null;
        
        Map<String, Object> response = doctorService.updateDoctorProfile(dtoken, fees, address, available);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDoctorDashboard(@RequestHeader("dtoken") String dtoken) {
        Map<String, Object> response = doctorService.getDoctorDashboard(dtoken);
        return ResponseEntity.ok(response);
    }
    
    private Address convertToAddress(Map<String, String> addressMap) {
        Address address = new Address();
        if (addressMap != null) {
            address.setLine1(addressMap.get("line1"));
            address.setLine2(addressMap.get("line2"));
        }
        return address;
    }
}
