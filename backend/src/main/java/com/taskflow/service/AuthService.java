package com.taskflow.service;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import com.taskflow.dto.request.*;
import com.taskflow.dto.response.AuthResponse;
import com.taskflow.entity.User;
import com.taskflow.repository.UserRepository;
import com.taskflow.security.JwtService;
import lombok.RequiredArgsConstructor;
@Service
@RequiredArgsConstructor
public class AuthService {
 private final UserRepository userRepository;
 private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;
 private final JwtService jwtService;
 private final AuthenticationManager authenticationManager;
 public AuthResponse register(RegisterRequest request){
  if(userRepository.existsByEmail(request.getEmail())) throw new IllegalArgumentException("EMAIL_ALREADY_IN_USE");
  User u=userRepository.save(User.builder().name(request.getName()).email(request.getEmail()).password(passwordEncoder.encode(request.getPassword())).build());
  return AuthResponse.builder().token(jwtService.generateToken(u.getId(),u.getEmail())).user(AuthResponse.UserDto.builder().id(u.getId()).name(u.getName()).email(u.getEmail()).build()).build();
 }
 public AuthResponse login(LoginRequest request){
  try{
    authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getEmail(),request.getPassword()));
  }
  catch(AuthenticationException ex){
    throw new BadCredentialsException("Invalid credentials");

  }
  User u=userRepository.findByEmail(request.getEmail()).orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
  return AuthResponse.builder().token(jwtService.generateToken(u.getId(),u.getEmail())).user(AuthResponse.UserDto.builder().id(u.getId()).name(u.getName()).email(u.getEmail()).build()).build();
 }
}
