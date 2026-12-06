package com.example.auth.service;
import java.security.SecureRandom; import java.util.concurrent.ConcurrentHashMap; import org.springframework.stereotype.Service;
@Service public class OtpStore {
 private record Entry(String value,long expires){} private final ConcurrentHashMap<String,Entry> values=new ConcurrentHashMap<>(); private final SecureRandom random=new SecureRandom();
 public String issue(String email){String otp=String.format("%06d",random.nextInt(1_000_000));values.put(email.toLowerCase(),new Entry(otp,System.currentTimeMillis()+300_000));return otp;}
 public boolean verify(String email,String otp){Entry e=values.get(email.toLowerCase());if(e==null||e.expires()<System.currentTimeMillis()||!e.value().equals(otp))return false;values.remove(email.toLowerCase());return true;}
}
