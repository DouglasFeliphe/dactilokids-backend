package com.dactilokids.api.entity;

import com.dactilokids.api.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "missions")
public class Mission extends BaseEntity {

  @NotBlank
  @Column(name = "key", nullable = false, length = 30, unique = true)
  private String key;

  @NotBlank
  @Column(nullable = false, length = 80)
  private String name;

  @NotBlank
  @Column(nullable = false, columnDefinition = "text")
  private String description;

  @NotBlank
  @Column(nullable = false, length = 16)
  private String icon;

  @Column(nullable = false)
  private boolean enabled = true;

  @NotNull
  @Column(name = "sort_order", nullable = false)
  private Integer order;

  @NotBlank
  @Column(nullable = false, length = 20)
  private String difficulty;

  @NotNull
  @JdbcTypeCode(SqlTypes.JSON)
  @Column(columnDefinition = "jsonb", nullable = false)
  private List<String> items = new ArrayList<>();

  public String getKey() {
    return key;
  }

  public void setKey(String key) {
    this.key = key;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public String getIcon() {
    return icon;
  }

  public void setIcon(String icon) {
    this.icon = icon;
  }

  public boolean isEnabled() {
    return enabled;
  }

  public void setEnabled(boolean enabled) {
    this.enabled = enabled;
  }

  public Integer getOrder() {
    return order;
  }

  public void setOrder(Integer order) {
    this.order = order;
  }

  public String getDifficulty() {
    return difficulty;
  }

  public void setDifficulty(String difficulty) {
    this.difficulty = difficulty;
  }

  public List<String> getItems() {
    return items;
  }

  public void setItems(List<String> items) {
    this.items = items;
  }
}
