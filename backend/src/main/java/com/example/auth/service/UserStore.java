package com.example.auth.service;
import java.util.*; import java.util.concurrent.ConcurrentHashMap;
import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.stereotype.Service;
@Service
public class UserStore {
 public record User(String username,String email,String passwordHash,String role) {}
 private final Map<String,User> users = new ConcurrentHashMap<>();
 private final PasswordEncoder encoder;
 public UserStore(PasswordEncoder encoder) { this.encoder=encoder; }
 public User register(String username,String email,String password,String role) {
  String key=username.toLowerCase(Locale.ROOT);
  if(users.containsKey(key) || users.values().stream().anyMatch(u->u.email().equalsIgnoreCase(email))) throw new IllegalArgumentException("Username or email already exists");
  User user=new User(username,email,encoder.encode(password),role); users.put(key,user); return user;
 }
 public Optional<User> find(String username) { return Optional.ofNullable(users.get(username.toLowerCase(Locale.ROOT))); }
}
