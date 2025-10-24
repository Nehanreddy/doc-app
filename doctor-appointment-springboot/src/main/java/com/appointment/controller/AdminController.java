package com.appointment.controller;

import com.appointment.dto.*;
import com.appointment.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    
    @Autowired
    private AdminService adminService;
    
    @PostMapping("/login")
    public ResponseEntity<ApiResponse> loginAdmin(@RequestBody LoginRequest request) {
        ApiResponse response = adminService.loginAdmin(request);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/add-doctor")
    public ResponseEntity<ApiResponse> addDoctor(
            @RequestHeader("atoken") String atoken,
            @RequestParam("name") String name,
            @RequestParam("email") String email,
            @RequestParam("password") String password,
            @RequestParam("speciality") String speciality,
            @RequestParam("degree") String degree,
            @RequestParam("experience") String experience,
            @RequestParam("about") String about,
            @RequestParam("fees") Integer fees,
            @RequestParam("address") String address,
            @RequestParam("image") MultipartFile image) {
        
        ApiResponse response = adminService.addDoctor(name, email, password, speciality, 
            degree, experience, about, fees, address, image);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/appointments")
    public ResponseEntity<ApiResponse> getAllAppointments(@RequestHeader("atoken") String atoken) {
        ApiResponse response = adminService.getAllAppointments();
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/cancel-appointment")
    public ResponseEntity<ApiResponse> cancelAppointment(
            @RequestHeader("atoken") String atoken,
            @RequestBody Map<String, String> request) {
        
        ApiResponse response = adminService.cancelAppointment(request.get("appointmentId"));
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/all-doctors")
    public ResponseEntity<ApiResponse> getAllDoctors(@RequestHeader("atoken") String atoken) {
        ApiResponse response = adminService.getAllDoctors();
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/change-availability")
    public ResponseEntity<ApiResponse> changeAvailability(
            @RequestHeader("atoken") String atoken,
            @RequestBody Map<String, String> request) {
        
        ApiResponse response = adminService.changeAvailability(request.get("docId"));
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse> getAdminDashboard(@RequestHeader("atoken") String atoken) {
        ApiResponse response = adminService.getAdminDashboard();
        return ResponseEntity.ok(response);
    }
}
