package com.example.auth.controller;
import com.example.auth.dto.AuthDtos.MessageResponse; import com.example.auth.entity.Product; import com.example.auth.repository.ProductRepository; import jakarta.validation.Valid; import org.springframework.data.domain.*; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*;
@RestController public class AppController {
 private final ProductRepository products; public AppController(ProductRepository products){this.products=products;}
 @GetMapping("/api/dashboard") public MessageResponse dashboard(Authentication auth){return new MessageResponse("Welcome "+auth.getName());}
 @GetMapping("/api/settings") public MessageResponse settings(Authentication auth){return new MessageResponse("Settings access granted for "+auth.getName());}
 @PostMapping("/api/products") public Product create(@Valid @RequestBody Product p){p.setId(null);return products.save(p);}
 @GetMapping("/api/products") public Page<Product> list(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size,@RequestParam(defaultValue="id") String sort,@RequestParam(defaultValue="asc") String direction,@RequestParam(defaultValue="") String search){if(page<0||size<1||size>100)throw new IllegalArgumentException("Invalid pagination values");Sort s=Sort.by(sort);s=direction.equalsIgnoreCase("desc")?s.descending():s.ascending();Pageable pageable=PageRequest.of(page,size,s);return search.isBlank()?products.findAll(pageable):products.findByNameContainingIgnoreCase(search,pageable);}
 @GetMapping("/api/products/{id}") public Product get(@PathVariable Long id){return products.findById(id).orElseThrow(()->new java.util.NoSuchElementException("Product not found"));}
 @PutMapping("/api/products/{id}") public Product update(@PathVariable Long id,@Valid @RequestBody Product p){Product old=get(id);old.setName(p.getName());old.setDescription(p.getDescription());old.setPrice(p.getPrice());return products.save(old);}
 @DeleteMapping("/api/products/{id}") public MessageResponse delete(@PathVariable Long id){products.delete(get(id));return new MessageResponse("Product deleted");}
}
