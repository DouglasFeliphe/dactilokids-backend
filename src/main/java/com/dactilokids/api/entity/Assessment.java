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
@Table(name = "assessments")
public class Assessment extends BaseEntity {

  @NotNull
  @Column(name = "student_id", nullable = false)
  private Long studentId;

  @NotBlank
  @Column(name = "student_name", nullable = false, length = 120)
  private String studentName;

  @NotNull
  @Column(name = "class_id", nullable = false)
  private Long classId;

  @NotNull
  @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "UTC")
  @Column(nullable = false)
  private Instant date;

  @NotBlank
  @Column(nullable = false, length = 60)
  private String mode;

  @NotNull
  @Column(nullable = false)
  private Integer ppm;

  @NotNull
  @Column(nullable = false)
  private Integer accuracy;

  @NotBlank
  @Column(nullable = false, length = 10)
  private String grade;

  @NotNull
  @Column(nullable = false)
  private Integer hits;

  @NotNull
  @Column(nullable = false)
  private Integer attempts;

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

  public Instant getDate() {
    return date;
  }

  public void setDate(Instant date) {
    this.date = date;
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

  public String getGrade() {
    return grade;
  }

  public void setGrade(String grade) {
    this.grade = grade;
  }

  public Integer getHits() {
    return hits;
  }

  public void setHits(Integer hits) {
    this.hits = hits;
  }

  public Integer getAttempts() {
    return attempts;
  }

  public void setAttempts(Integer attempts) {
    this.attempts = attempts;
  }
}
