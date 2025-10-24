package com.appointment.service;

import com.appointment.dto.*;
import com.appointment.model.*;
import com.appointment.repository.*;
import com.appointment.security.JwtUtil;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private DoctorRepository doctorRepository;
    
    @Autowired
    private AppointmentRepository appointmentRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private Cloudinary cloudinary;
    
    public Map<String, Object> registerUser(RegisterRequest request) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (request.getName() == null || request.getEmail() == null || request.getPassword() == null) {
                response.put("success", false);
                response.put("message", "Missing Details");
                return response;
            }
            
            if (!isValidEmail(request.getEmail())) {
                response.put("success", false);
                response.put("message", "Please enter a valid email");
                return response;
            }
            
            if (request.getPassword().length() < 8) {
                response.put("success", false);
                response.put("message", "Please enter a strong password");
                return response;
            }
            
            if (userRepository.existsByEmail(request.getEmail())) {
                response.put("success", false);
                response.put("message", "User already exists");
                return response;
            }
            
            User user = new User();
            user.setName(request.getName());
            user.setEmail(request.getEmail());
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            
            User savedUser = userRepository.save(user);
            String token = jwtUtil.generateToken(savedUser.getId());
            
            response.put("success", true);
            response.put("token", token);
            
            return response;
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return response;
        }
    }
    
    public Map<String, Object> loginUser(LoginRequest request) {
        Map<String, Object> response = new HashMap<>();
        try {
            Optional<User> userOpt = userRepository.findByEmail(request.getEmail());
            
            if (!userOpt.isPresent()) {
                response.put("success", false);
                response.put("message", "User does not exist");
                return response;
            }
            
            User user = userOpt.get();
            
            if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                response.put("success", false);
                response.put("message", "Invalid credentials");
                return response;
            }
            
            String token = jwtUtil.generateToken(user.getId());
            
            response.put("success", true);
            response.put("token", token);
            
            return response;
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return response;
        }
    }
    
    public Map<String, Object> getProfile(String token) {
        Map<String, Object> response = new HashMap<>();
        try {
            String userId = jwtUtil.extractId(token);
            Optional<User> userOpt = userRepository.findById(userId);
            
            if (!userOpt.isPresent()) {
                response.put("success", false);
                response.put("message", "User not found");
                return response;
            }
            
            User user = userOpt.get();
            user.setPassword(null);
            
            response.put("success", true);
            response.put("userData", user);
            
            return response;
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return response;
        }
    }
    
    public Map<String, Object> updateProfile(String token, String name, String phone, String address, 
                                     String dob, String gender, MultipartFile image) {
        Map<String, Object> response = new HashMap<>();
        try {
            String userId = jwtUtil.extractId(token);
            
            if (name == null || phone == null || dob == null || gender == null) {
                response.put("success", false);
                response.put("message", "Data Missing");
                return response;
            }
            
            Optional<User> userOpt = userRepository.findById(userId);
            if (!userOpt.isPresent()) {
                response.put("success", false);
                response.put("message", "User not found");
                return response;
            }
            
            User user = userOpt.get();
            user.setName(name);
            user.setPhone(phone);
            user.setDob(dob);
            user.setGender(gender);
            
            if (address != null) {
                user.setAddress(parseAddress(address));
            }
            
            if (image != null && !image.isEmpty()) {
                Map uploadResult = cloudinary.uploader().upload(image.getBytes(), 
                    ObjectUtils.asMap("resource_type", "image"));
                String imageUrl = (String) uploadResult.get("secure_url");
                user.setImage(imageUrl);
            }
            
            userRepository.save(user);
            
            response.put("success", true);
            response.put("message", "Profile Updated");
            
            return response;
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return response;
        }
    }
    
    public Map<String, Object> bookAppointment(String token, BookAppointmentRequest request) {
        Map<String, Object> response = new HashMap<>();
        try {
            String userId = jwtUtil.extractId(token);
            
            Optional<Doctor> doctorOpt = doctorRepository.findById(request.getDocId());
            if (!doctorOpt.isPresent()) {
                response.put("success", false);
                response.put("message", "Doctor not found");
                return response;
            }
            
            Doctor doctor = doctorOpt.get();
            
            if (!doctor.getAvailable()) {
                response.put("success", false);
                response.put("message", "Doctor Not Available");
                return response;
            }
            
            Map<String, Object> slotsBooked = doctor.getSlots_booked();
            
            if (slotsBooked.containsKey(request.getSlotDate())) {
                List<String> bookedTimes = (List<String>) slotsBooked.get(request.getSlotDate());
                if (bookedTimes.contains(request.getSlotTime())) {
                    response.put("success", false);
                    response.put("message", "Slot Not Available");
                    return response;
                }
                bookedTimes.add(request.getSlotTime());
            } else {
                List<String> newSlot = new ArrayList<>();
                newSlot.add(request.getSlotTime());
                slotsBooked.put(request.getSlotDate(), newSlot);
            }
            
            Optional<User> userOpt = userRepository.findById(userId);
            if (!userOpt.isPresent()) {
                response.put("success", false);
                response.put("message", "User not found");
                return response;
            }
            
            User user = userOpt.get();
            user.setPassword(null);
            
            Doctor docData = new Doctor();
            docData.setId(doctor.getId());
            docData.setName(doctor.getName());
            docData.setImage(doctor.getImage());
            docData.setSpeciality(doctor.getSpeciality());
            docData.setDegree(doctor.getDegree());
            docData.setExperience(doctor.getExperience());
            docData.setAbout(doctor.getAbout());
            docData.setFees(doctor.getFees());
            docData.setAddress(doctor.getAddress());
            
            Appointment appointment = new Appointment();
            appointment.setUserId(userId);
            appointment.setDocId(request.getDocId());
            appointment.setUserData(user);
            appointment.setDocData(docData);
            appointment.setAmount(doctor.getFees());
            appointment.setSlotTime(request.getSlotTime());
            appointment.setSlotDate(request.getSlotDate());
            appointment.setDate(System.currentTimeMillis());
            
            appointmentRepository.save(appointment);
            
            doctor.setSlots_booked(slotsBooked);
            doctorRepository.save(doctor);
            
            response.put("success", true);
            response.put("message", "Appointment Booked");
            
            return response;
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return response;
        }
    }
    
    public Map<String, Object> listAppointments(String token) {
        Map<String, Object> response = new HashMap<>();
        try {
            String userId = jwtUtil.extractId(token);
            List<Appointment> appointments = appointmentRepository.findByUserId(userId);
            
            response.put("success", true);
            response.put("appointments", appointments);
            
            return response;
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return response;
        }
    }
    
    public Map<String, Object> cancelAppointment(String token, String appointmentId) {
        Map<String, Object> response = new HashMap<>();
        try {
            String userId = jwtUtil.extractId(token);
            
            Optional<Appointment> appointmentOpt = appointmentRepository.findById(appointmentId);
            if (!appointmentOpt.isPresent()) {
                response.put("success", false);
                response.put("message", "Appointment not found");
                return response;
            }
            
            Appointment appointment = appointmentOpt.get();
            
            if (!appointment.getUserId().equals(userId)) {
                response.put("success", false);
                response.put("message", "Unauthorized action");
                return response;
            }
            
            appointment.setCancelled(true);
            appointmentRepository.save(appointment);
            
            Optional<Doctor> doctorOpt = doctorRepository.findById(appointment.getDocId());
            if (doctorOpt.isPresent()) {
                Doctor doctor = doctorOpt.get();
                Map<String, Object> slotsBooked = doctor.getSlots_booked();
                
                if (slotsBooked.containsKey(appointment.getSlotDate())) {
                    List<String> bookedTimes = (List<String>) slotsBooked.get(appointment.getSlotDate());
                    bookedTimes.remove(appointment.getSlotTime());
                    slotsBooked.put(appointment.getSlotDate(), bookedTimes);
                    doctor.setSlots_booked(slotsBooked);
                    doctorRepository.save(doctor);
                }
            }
            
            response.put("success", true);
            response.put("message", "Appointment Cancelled");
            
            return response;
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return response;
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
