package com.rememberme.service;

import com.rememberme.dto.AuthResponse;
import com.rememberme.dto.LoginRequest;
import com.rememberme.dto.RegisterRequest;
import com.rememberme.dto.UserProfileResponse;
import com.rememberme.entity.Caregiver;
import com.rememberme.entity.Patient;
import com.rememberme.entity.Role;
import com.rememberme.entity.User;
import com.rememberme.exception.ApiException;
import com.rememberme.repository.CaregiverRepository;
import com.rememberme.repository.PatientRepository;
import com.rememberme.repository.UserRepository;
import com.rememberme.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final CaregiverRepository caregiverRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PatientRepository patientRepository,
            CaregiverRepository caregiverRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.patientRepository = patientRepository;
        this.caregiverRepository = caregiverRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedUsername = request.username().trim().toLowerCase();
        String normalizedEmail = request.email().trim().toLowerCase();

        if (userRepository.existsByUsernameIgnoreCase(normalizedUsername)) {
            throw new ApiException(HttpStatus.CONFLICT, "This username is already taken.");
        }
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ApiException(HttpStatus.CONFLICT, "This email is already registered.");
        }

        User user = new User();
        user.setUsername(normalizedUsername);
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        user.setActive(true);
        user = userRepository.save(user);

        String displayName = (request.fullName() != null && !request.fullName().isBlank())
                ? request.fullName().trim()
                : normalizedUsername;

        if (request.role() == Role.PATIENT) {
            Patient patient = new Patient();
            patient.setUser(user);
            patient.setFullName(displayName);
            patient.setAge(request.age());
            patientRepository.save(patient);
        } else {
            Caregiver caregiver = new Caregiver();
            caregiver.setUser(user);
            caregiver.setFullName(displayName);
            caregiver.setAge(request.age());
            caregiver.setPhone(request.phone() != null && !request.phone().isBlank() ? request.phone().trim() : null);
            caregiverRepository.save(caregiver);
        }

        String token = jwtService.generateToken(user);
        return new AuthResponse(token, "Bearer", jwtService.getExpirationMs(), buildProfile(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String identifier = request.identifier().trim();
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(identifier, request.password())
        );

        User user = userRepository.findByIdentifier(identifier)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Incorrect username/email or password."));

        String token = jwtService.generateToken(user);
        return new AuthResponse(token, "Bearer", jwtService.getExpirationMs(), buildProfile(user));
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getProfileByUsername(String username) {
        User user = userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));
        return buildProfile(user);
    }

    private UserProfileResponse buildProfile(User user) {
        if (user.getRole() == Role.PATIENT) {
            Patient patient = patientRepository.findByUserId(user.getId()).orElse(null);
            return new UserProfileResponse(
                    user.getId(),
                    patient != null ? patient.getId() : null,
                    null,
                    user.getUsername(),
                    patient != null ? patient.getFullName() : user.getUsername(),
                    user.getEmail(),
                    patient != null ? patient.getAge() : null,
                    user.getRole(),
                    user.getPreferredLanguage(),
                    patient != null ? patient.getBloodGroup() : null,
                    patient != null ? patient.getEmergencyContact() : null,
                    patient != null ? patient.getNotes() : null,
                    null
            );
        }

        Caregiver caregiver = caregiverRepository.findByUserId(user.getId()).orElse(null);
        return new UserProfileResponse(
                user.getId(),
                null,
                caregiver != null ? caregiver.getId() : null,
                user.getUsername(),
                caregiver != null ? caregiver.getFullName() : user.getUsername(),
                user.getEmail(),
                caregiver != null ? caregiver.getAge() : null,
                user.getRole(),
                user.getPreferredLanguage(),
                null,
                null,
                null,
                caregiver != null ? caregiver.getPhone() : null
        );
    }
}
