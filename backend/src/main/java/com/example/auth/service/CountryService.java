package com.example.auth.service;
import java.net.*; import java.net.http.*; import java.time.Duration; import java.util.Set;
import org.springframework.beans.factory.annotation.Value; import org.springframework.stereotype.Service;
@Service public class CountryService {
 private final Set<String> blocked; private final boolean allowPrivate;
 public CountryService(@Value("${app.geo.blocked-countries}") String countries,@Value("${app.geo.allow-private-addresses:true}") boolean allowPrivate){blocked=Set.of(countries.split(","));this.allowPrivate=allowPrivate;}
 public String countryCode(String ip){
  try { InetAddress addr=InetAddress.getByName(ip); if(addr.isAnyLocalAddress()||addr.isLoopbackAddress()||addr.isSiteLocalAddress()){if(allowPrivate)return "IN";throw new IllegalArgumentException("Unable to verify country for private IP");}
   HttpRequest req=HttpRequest.newBuilder(URI.create("http://ip-api.com/json/"+ip+"?fields=status,countryCode")).timeout(Duration.ofSeconds(4)).GET().build();
   String body=HttpClient.newHttpClient().send(req,HttpResponse.BodyHandlers.ofString()).body();
   if(!body.contains("success")||!body.contains("countryCode"))throw new IllegalArgumentException("Country lookup failed");
   int i=body.indexOf("countryCode"); int colon=body.indexOf(':',i); int q1=body.indexOf('"',colon); int q2=body.indexOf('"',q1+1); return body.substring(q1+1,q2);
  }catch(IllegalArgumentException e){throw e;}catch(Exception e){throw new IllegalArgumentException("Could not verify sign-up country; please try again");}
 }
 public void assertAllowed(String ip){String code=countryCode(ip);if(blocked.contains(code))throw new IllegalArgumentException("Sign-up is not permitted from your country");}
}
