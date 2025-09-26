package com.researchhub.service;

import com.researchhub.dto.AuthRequest;
import com.researchhub.dto.AuthResponse;
import com.researchhub.dto.RegisterRequest;
import com.researchhub.entity.User;
import com.researchhub.repository.UserRepository;
import com.researchhub.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
    }

    public AuthResponse login(AuthRequest authRequest) {
        User user = (User) loadUserByUsername(authRequest.getEmail());
        
        // Use password encoder to check password
        if (!passwordEncoder.matches(authRequest.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }
        
        String token = jwtUtil.generateToken(user);
        
        return new AuthResponse(token, user);
    }

    public AuthResponse register(RegisterRequest registerRequest) {
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        // Enforce admin restrictions
        User.Role requestedRole = User.Role.valueOf(registerRequest.getRole().toUpperCase());
        if (requestedRole == User.Role.ADMIN) {
            throw new RuntimeException("Admin role cannot be assigned during registration. Only the super admin can assign admin roles.");
        }

        User user = new User();
        user.setName(registerRequest.getName());
        user.setEmail(registerRequest.getEmail());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setRole(requestedRole);

        User savedUser = userRepository.save(user);
        String token = jwtUtil.generateToken(savedUser);
        
        return new AuthResponse(token, savedUser);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }

    public User updateUser(Long id, User userDetails, String currentUserEmail) {
        User user = getUserById(id);
        
        // Check if trying to change role to ADMIN
        if (userDetails.getRole() == User.Role.ADMIN && user.getRole() != User.Role.ADMIN) {
            // Only manidharc@gmail.com can promote users to admin
            if (!"manidharc@gmail.com".equals(currentUserEmail)) {
                throw new RuntimeException("Only the super admin can promote users to admin role.");
            }
        }
        
        // Prevent demoting manidharc@gmail.com from admin
        if ("manidharc@gmail.com".equals(user.getEmail()) && userDetails.getRole() != User.Role.ADMIN) {
            throw new RuntimeException("Super admin role cannot be changed.");
        }
        
        user.setName(userDetails.getName());
        user.setEmail(userDetails.getEmail());
        user.setRole(userDetails.getRole());
        return userRepository.save(user);
    }

    public User promoteToAdmin(Long id, String currentUserEmail) {
        // Only manidharc@gmail.com can promote users to admin
        if (!"manidharc@gmail.com".equals(currentUserEmail)) {
            throw new RuntimeException("Only the super admin can promote users to admin role.");
        }
        
        User user = getUserById(id);
        user.setRole(User.Role.ADMIN);
        return userRepository.save(user);
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    public long getUserCountByRole(User.Role role) {
        return userRepository.countByRole(role);
    }
}
