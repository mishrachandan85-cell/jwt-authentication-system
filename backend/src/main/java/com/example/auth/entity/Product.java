package com.example.auth.entity;
import jakarta.persistence.*; import jakarta.validation.constraints.*; import java.math.BigDecimal;
@Entity @Table(name="products") public class Product {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @NotBlank @Size(max=120) private String name;
 @Size(max=1000) private String description;
 @NotNull @DecimalMin("0.0") @Column(precision=12,scale=2) private BigDecimal price;
 public Product(){} public Long getId(){return id;} public void setId(Long id){this.id=id;} public String getName(){return name;} public void setName(String name){this.name=name;} public String getDescription(){return description;} public void setDescription(String description){this.description=description;} public BigDecimal getPrice(){return price;} public void setPrice(BigDecimal price){this.price=price;}
}
