package com.appointment.controller;

import com.appointment.dto.*;
import com.appointment.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerUser(@RequestBody RegisterRequest request) {
        Map<String, Object> response = userService.registerUser(request);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> loginUser(@RequestBody LoginRequest request) {
        Map<String, Object> response = userService.loginUser(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/get-profile")
    public ResponseEntity<Map<String, Object>> getProfile(@RequestHeader("token") String token) {
        Map<String, Object> response = userService.getProfile(token);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/update-profile")
    public ResponseEntity<Map<String, Object>> updateProfile(
            @RequestHeader("token") String token,
            @RequestParam("name") String name,
            @RequestParam("phone") String phone,
            @RequestParam("address") String address,
            @RequestParam("dob") String dob,
            @RequestParam("gender") String gender,
            @RequestParam(value = "image", required = false) MultipartFile image) {
        
        Map<String, Object> response = userService.updateProfile(token, name, phone, address, dob, gender, image);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/book-appointment")
    public ResponseEntity<Map<String, Object>> bookAppointment(
            @RequestHeader("token") String token,
            @RequestBody BookAppointmentRequest request) {
        
        Map<String, Object> response = userService.bookAppointment(token, request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/appointments")
    public ResponseEntity<Map<String, Object>> listAppointments(@RequestHeader("token") String token) {
        Map<String, Object> response = userService.listAppointments(token);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/cancel-appointment")
    public ResponseEntity<Map<String, Object>> cancelAppointment(
            @RequestHeader("token") String token,
            @RequestBody Map<String, String> request) {
        
        Map<String, Object> response = userService.cancelAppointment(token, request.get("appointmentId"));
        return ResponseEntity.ok(response);
    }
}
