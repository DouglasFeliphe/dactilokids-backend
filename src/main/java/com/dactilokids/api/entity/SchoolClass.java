package com.dactilokids.api.entity;

import com.dactilokids.api.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "classes")
public class SchoolClass extends BaseEntity {

  @NotBlank
  @Column(nullable = false, length = 80)
  private String name;

  @NotBlank
  @Column(nullable = false, length = 40)
  private String grade;

  @NotBlank
  @Column(nullable = false, length = 40)
  private String period;

  @NotBlank
  @Column(nullable = false, length = 160)
  private String school;

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getGrade() {
    return grade;
  }

  public void setGrade(String grade) {
    this.grade = grade;
  }

  public String getPeriod() {
    return period;
  }

  public void setPeriod(String period) {
    this.period = period;
  }

  public String getSchool() {
    return school;
  }

  public void setSchool(String school) {
    this.school = school;
  }
}
