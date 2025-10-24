package com.appointment.service;

import com.appointment.dto.*;
import com.appointment.model.*;
import com.appointment.repository.*;
import com.appointment.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class DoctorService {
    
    @Autowired
    private DoctorRepository doctorRepository;
    
    @Autowired
    private AppointmentRepository appointmentRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    public Map<String, Object> loginDoctor(LoginRequest request) {
        Map<String, Object> response = new HashMap<>();
        try {
            Optional<Doctor> doctorOpt = doctorRepository.findByEmail(request.getEmail());
            
            if (!doctorOpt.isPresent()) {
                response.put("success", false);
                response.put("message", "Invalid credentials");
                return response;
            }
            
            Doctor doctor = doctorOpt.get();
            
            if (!passwordEncoder.matches(request.getPassword(), doctor.getPassword())) {
                response.put("success", false);
                response.put("message", "Invalid credentials");
                return response;
            }
            
            String token = jwtUtil.generateToken(doctor.getId());
            
            response.put("success", true);
            response.put("token", token);
            
            return response;
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return response;
        }
    }
    
    public Map<String, Object> getAppointments(String dtoken) {
        Map<String, Object> response = new HashMap<>();
        try {
            String docId = jwtUtil.extractId(dtoken);
            List<Appointment> appointments = appointmentRepository.findByDocId(docId);
            
            response.put("success", true);
            response.put("appointments", appointments);
            
            return response;
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return response;
        }
    }
    
    public Map<String, Object> cancelAppointment(String dtoken, String appointmentId) {
        Map<String, Object> response = new HashMap<>();
        try {
            String docId = jwtUtil.extractId(dtoken);
            
            Optional<Appointment> appointmentOpt = appointmentRepository.findById(appointmentId);
            if (!appointmentOpt.isPresent()) {
                response.put("success", false);
                response.put("message", "Appointment not found");
                return response;
            }
            
            Appointment appointment = appointmentOpt.get();
            
            if (appointment.getDocId().equals(docId)) {
                appointment.setCancelled(true);
                appointmentRepository.save(appointment);
                response.put("success", true);
                response.put("message", "Appointment Cancelled");
                return response;
            }
            
            response.put("success", false);
            response.put("message", "Unauthorized action");
            return response;
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return response;
        }
    }
    
    public Map<String, Object> completeAppointment(String dtoken, String appointmentId) {
        Map<String, Object> response = new HashMap<>();
        try {
            String docId = jwtUtil.extractId(dtoken);
            
            Optional<Appointment> appointmentOpt = appointmentRepository.findById(appointmentId);
            if (!appointmentOpt.isPresent()) {
                response.put("success", false);
                response.put("message", "Appointment not found");
                return response;
            }
            
            Appointment appointment = appointmentOpt.get();
            
            if (appointment.getDocId().equals(docId)) {
                appointment.setIsCompleted(true);
                appointmentRepository.save(appointment);
                response.put("success", true);
                response.put("message", "Appointment Completed");
                return response;
            }
            
            response.put("success", false);
            response.put("message", "Unauthorized action");
            return response;
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return response;
        }
    }
    
    public Map<String, Object> getDoctorsList() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Doctor> doctors = doctorRepository.findAll();
            
            doctors.forEach(doctor -> {
                doctor.setPassword(null);
                doctor.setEmail(null);
            });
            
            response.put("success", true);
            response.put("doctors", doctors);
            
            return response;
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return response;
        }
    }
    
    public Map<String, Object> changeAvailability(String dtoken) {
        Map<String, Object> response = new HashMap<>();
        try {
            String docId = jwtUtil.extractId(dtoken);
            
            Optional<Doctor> doctorOpt = doctorRepository.findById(docId);
            if (!doctorOpt.isPresent()) {
                response.put("success", false);
                response.put("message", "Doctor not found");
                return response;
            }
            
            Doctor doctor = doctorOpt.get();
            doctor.setAvailable(!doctor.getAvailable());
            doctorRepository.save(doctor);
            
            response.put("success", true);
            response.put("message", "Availability Changed");
            
            return response;
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return response;
        }
    }
    
    public Map<String, Object> getDoctorProfile(String dtoken) {
        Map<String, Object> response = new HashMap<>();
        try {
            String docId = jwtUtil.extractId(dtoken);
            
            Optional<Doctor> doctorOpt = doctorRepository.findById(docId);
            if (!doctorOpt.isPresent()) {
                response.put("success", false);
                response.put("message", "Doctor not found");
                return response;
            }
            
            Doctor doctor = doctorOpt.get();
            doctor.setPassword(null);
            
            response.put("success", true);
            response.put("profileData", doctor);
            
            return response;
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return response;
        }
    }
    
    public Map<String, Object> updateDoctorProfile(String dtoken, Integer fees, Address address, Boolean available) {
        Map<String, Object> response = new HashMap<>();
        try {
            String docId = jwtUtil.extractId(dtoken);
            
            Optional<Doctor> doctorOpt = doctorRepository.findById(docId);
            if (!doctorOpt.isPresent()) {
                response.put("success", false);
                response.put("message", "Doctor not found");
                return response;
            }
            
            Doctor doctor = doctorOpt.get();
            if (fees != null) doctor.setFees(fees);
            if (address != null) doctor.setAddress(address);
            if (available != null) doctor.setAvailable(available);
            
            doctorRepository.save(doctor);
            
            response.put("success", true);
            response.put("message", "Profile Updated");
            
            return response;
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return response;
        }
    }
    
    public Map<String, Object> getDoctorDashboard(String dtoken) {
        Map<String, Object> response = new HashMap<>();
        try {
            String docId = jwtUtil.extractId(dtoken);
            
            List<Appointment> appointments = appointmentRepository.findByDocId(docId);
            
            int earnings = 0;
            for (Appointment appointment : appointments) {
                if (appointment.getIsCompleted() || appointment.getPayment()) {
                    earnings += appointment.getAmount();
                }
            }
            
            Set<String> uniquePatients = appointments.stream()
                .map(Appointment::getUserId)
                .collect(Collectors.toSet());
            
            Map<String, Object> dashData = new HashMap<>();
            dashData.put("earnings", earnings);
            dashData.put("appointments", appointments.size());
            dashData.put("patients", uniquePatients.size());
            
            List<Appointment> latestAppointments = new ArrayList<>(appointments);
            Collections.reverse(latestAppointments);
            dashData.put("latestAppointments", latestAppointments);
            
            response.put("success", true);
            response.put("dashData", dashData);
            
            return response;
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return response;
        }
    }
}
