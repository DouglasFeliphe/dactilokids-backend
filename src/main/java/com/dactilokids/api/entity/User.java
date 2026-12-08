package com.dactilokids.api.entity;

import com.dactilokids.api.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "users")
public class User extends BaseEntity {

  @NotBlank
  @Column(nullable = false, length = 120)
  private String name;

  @NotBlank
  @Email
  @Column(nullable = false, length = 160, unique = true)
  private String email;

  @NotBlank
  @Column(nullable = false, length = 255)
  private String password;

  @NotBlank
  @Column(nullable = false, length = 20)
  private String role = "professor";

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
  }

  public String getRole() {
    return role;
  }

  public void setRole(String role) {
    this.role = role;
  }
}
