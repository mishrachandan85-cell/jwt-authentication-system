package com.example.auth.dto;
import jakarta.validation.constraints.*;
public class AuthDtos {
 public record RegisterRequest(@NotBlank @Size(min=8,max=50) String username,
   @NotBlank @Email @Pattern(regexp="^(?=.*@)(?=.*_).+$", message="Email must contain @ and _") String email,
   @NotBlank @Size(min=8,max=12) @Pattern(regexp="^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,12}$", message="Password must contain uppercase, lowercase, number and special character") String password,
   @NotBlank @Pattern(regexp="^(Standard User|Administrator)$", message="User type must be Standard User or Administrator") String userType) {}
 public record LoginRequest(@NotBlank String username, @NotBlank String password) {}
 public record OtpRequest(@Email @NotBlank String email) {}
 public record OtpVerifyRequest(@Email @NotBlank String email, @NotBlank String otp) {}
 public record AuthResponse(String token, String tokenType, long expiresInSeconds, String username, String role, String message) {}
 public record MessageResponse(String message) {}
}
