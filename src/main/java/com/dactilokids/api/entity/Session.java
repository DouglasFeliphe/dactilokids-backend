package com.dactilokids.api.entity;

import com.dactilokids.api.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

@Entity
@Table(name = "sessions")
public class Session extends BaseEntity {

  @NotNull
  @Column(name = "student_id", nullable = false)
  private Long studentId;

  @NotBlank
  @Column(name = "student_name", nullable = false, length = 120)
  private String studentName;

  @NotNull
  @Column(name = "class_id", nullable = false)
  private Long classId;

  @NotBlank
  @Column(name = "class_name", nullable = false, length = 80)
  private String className;

  @NotNull
  @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "UTC")
  @Column(name = "started_at", nullable = false)
  private Instant startedAt;

  @NotNull
  @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "UTC")
  @Column(name = "last_activity", nullable = false)
  private Instant lastActivity;

  @NotBlank
  @Column(nullable = false, length = 10)
  private String status;

  @NotBlank
  @Column(nullable = false, length = 60)
  private String mode;

  @NotNull
  @Column(nullable = false)
  private Integer ppm;

  @NotNull
  @Column(nullable = false)
  private Integer accuracy;

  @NotNull
  @Column(nullable = false)
  private Integer combo;

  @NotBlank
  @Column(name = "last_key", nullable = false, length = 8)
  private String lastKey;

  public Long getStudentId() {
    return studentId;
  }

  public void setStudentId(Long studentId) {
    this.studentId = studentId;
  }

  public String getStudentName() {
    return studentName;
  }

  public void setStudentName(String studentName) {
    this.studentName = studentName;
  }

  public Long getClassId() {
    return classId;
  }

  public void setClassId(Long classId) {
    this.classId = classId;
  }

  public String getClassName() {
    return className;
  }

  public void setClassName(String className) {
    this.className = className;
  }

  public Instant getStartedAt() {
    return startedAt;
  }

  public void setStartedAt(Instant startedAt) {
    this.startedAt = startedAt;
  }

  public Instant getLastActivity() {
    return lastActivity;
  }

  public void setLastActivity(Instant lastActivity) {
    this.lastActivity = lastActivity;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public String getMode() {
    return mode;
  }

  public void setMode(String mode) {
    this.mode = mode;
  }

  public Integer getPpm() {
    return ppm;
  }

  public void setPpm(Integer ppm) {
    this.ppm = ppm;
  }

  public Integer getAccuracy() {
    return accuracy;
  }

  public void setAccuracy(Integer accuracy) {
    this.accuracy = accuracy;
  }

  public Integer getCombo() {
    return combo;
  }

  public void setCombo(Integer combo) {
    this.combo = combo;
  }

  public String getLastKey() {
    return lastKey;
  }

  public void setLastKey(String lastKey) {
    this.lastKey = lastKey;
  }
}
