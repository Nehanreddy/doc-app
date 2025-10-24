package com.appointment.service;

import com.appointment.dto.*;
import com.appointment.model.*;
import com.appointment.repository.*;
import com.appointment.security.JwtUtil;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Service
public class AdminService {
    
    @Value("${admin.email}")
    private String adminEmail;
    
    @Value("${admin.password}")
    private String adminPassword;
    
    @Autowired
    private DoctorRepository doctorRepository;
    
    @Autowired
    private AppointmentRepository appointmentRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private Cloudinary cloudinary;
    
    public ApiResponse loginAdmin(LoginRequest request) {
        try {
            if (request.getEmail().equals(adminEmail) && request.getPassword().equals(adminPassword)) {
                String token = jwtUtil.generateAdminToken(request.getEmail(), request.getPassword());
                
                Map<String, String> data = new HashMap<>();
                data.put("token", token);
                
                return new ApiResponse(true, "Login successful", data);
            }
            
            return new ApiResponse(false, "Invalid credentials");
            
        } catch (Exception e) {
            return new ApiResponse(false, e.getMessage());
        }
    }
    
    public ApiResponse addDoctor(String name, String email, String password, String speciality,
                                 String degree, String experience, String about, Integer fees,
                                 String address, MultipartFile image) {
        try {
            // Validate input
            if (name == null || email == null || password == null || speciality == null ||
                degree == null || experience == null || about == null || fees == null || address == null) {
                return new ApiResponse(false, "Missing Details");
            }
            
            // Validate email
            if (!isValidEmail(email)) {
                return new ApiResponse(false, "Please enter a valid email");
            }
            
            // Validate password
            if (password.length() < 8) {
                return new ApiResponse(false, "Please enter a strong password");
            }
            
            // Upload image to Cloudinary
            if (image == null || image.isEmpty()) {
                return new ApiResponse(false, "Image is required");
            }
            
            Map uploadResult = cloudinary.uploader().upload(image.getBytes(),
                ObjectUtils.asMap("resource_type", "image"));
            String imageUrl = (String) uploadResult.get("secure_url");
            
            // Create doctor
            Doctor doctor = new Doctor();
            doctor.setName(name);
            doctor.setEmail(email);
            doctor.setPassword(passwordEncoder.encode(password));
            doctor.setImage(imageUrl);
            doctor.setSpeciality(speciality);
            doctor.setDegree(degree);
            doctor.setExperience(experience);
            doctor.setAbout(about);
            doctor.setFees(fees);
            doctor.setAddress(parseAddress(address));
            doctor.setDate(System.currentTimeMillis());
            
            doctorRepository.save(doctor);
            
            return new ApiResponse(true, "Doctor Added");
            
        } catch (Exception e) {
            return new ApiResponse(false, e.getMessage());
        }
    }
    
    public ApiResponse getAllAppointments() {
        try {
            List<Appointment> appointments = appointmentRepository.findAll();
            
            Map<String, Object> data = new HashMap<>();
            data.put("appointments", appointments);
            
            return new ApiResponse(true, "Appointments retrieved", data);
            
        } catch (Exception e) {
            return new ApiResponse(false, e.getMessage());
        }
    }
    
    public ApiResponse cancelAppointment(String appointmentId) {
        try {
            Optional<Appointment> appointmentOpt = appointmentRepository.findById(appointmentId);
            if (!appointmentOpt.isPresent()) {
                return new ApiResponse(false, "Appointment not found");
            }
            
            Appointment appointment = appointmentOpt.get();
            appointment.setCancelled(true);
            appointmentRepository.save(appointment);
            
            return new ApiResponse(true, "Appointment Cancelled");
            
        } catch (Exception e) {
            return new ApiResponse(false, e.getMessage());
        }
    }
    
    public ApiResponse getAllDoctors() {
        try {
            List<Doctor> doctors = doctorRepository.findAll();
            
            // Remove passwords
            doctors.forEach(doctor -> doctor.setPassword(null));
            
            Map<String, Object> data = new HashMap<>();
            data.put("doctors", doctors);
            
            return new ApiResponse(true, "Doctors retrieved", data);
            
        } catch (Exception e) {
            return new ApiResponse(false, e.getMessage());
        }
    }
    
    public ApiResponse changeAvailability(String docId) {
        try {
            Optional<Doctor> doctorOpt = doctorRepository.findById(docId);
            if (!doctorOpt.isPresent()) {
                return new ApiResponse(false, "Doctor not found");
            }
            
            Doctor doctor = doctorOpt.get();
            doctor.setAvailable(!doctor.getAvailable());
            doctorRepository.save(doctor);
            
            return new ApiResponse(true, "Availability Changed");
            
        } catch (Exception e) {
            return new ApiResponse(false, e.getMessage());
        }
    }
    
    public ApiResponse getAdminDashboard() {
        try {
            List<Doctor> doctors = doctorRepository.findAll();
            List<User> users = userRepository.findAll();
            List<Appointment> appointments = appointmentRepository.findAll();
            
            Map<String, Object> dashData = new HashMap<>();
            dashData.put("doctors", doctors.size());
            dashData.put("appointments", appointments.size());
            dashData.put("patients", users.size());
            
            List<Appointment> latestAppointments = new ArrayList<>(appointments);
            Collections.reverse(latestAppointments);
            dashData.put("latestAppointments", latestAppointments);
            
            Map<String, Object> data = new HashMap<>();
            data.put("dashData", dashData);
            
            return new ApiResponse(true, "Dashboard data retrieved", data);
            
        } catch (Exception e) {
            return new ApiResponse(false, e.getMessage());
        }
    }
    
    private boolean isValidEmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }
    
    private Address parseAddress(String addressJson) {
        try {
            addressJson = addressJson.replace("{", "").replace("}", "").replace("\"", "");
            String[] parts = addressJson.split(",");
            Address address = new Address();
            for (String part : parts) {
                String[] keyValue = part.split(":");
                if (keyValue.length == 2) {
                    String key = keyValue[0].trim();
                    String value = keyValue[1].trim();
                    if (key.equals("line1")) {
                        address.setLine1(value);
                    } else if (key.equals("line2")) {
                        address.setLine2(value);
                    }
                }
            }
            return address;
        } catch (Exception e) {
            return new Address();
        }
    }
}
