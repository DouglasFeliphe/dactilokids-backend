package com.dactilokids.api.entity;

import com.dactilokids.api.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "students")
public class Student extends BaseEntity {

  @NotBlank
  @Column(nullable = false, length = 120)
  private String name;

  @Column(name = "class_id")
  private Long classId;

  @NotBlank
  @Column(name = "avatar_color", nullable = false, length = 20)
  private String avatarColor;

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public Long getClassId() {
    return classId;
  }

  public void setClassId(Long classId) {
    this.classId = classId;
  }

  public String getAvatarColor() {
    return avatarColor;
  }

  public void setAvatarColor(String avatarColor) {
    this.avatarColor = avatarColor;
  }
}
