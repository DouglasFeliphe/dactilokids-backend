package com.dactilokids.api.entity;

import com.dactilokids.api.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "settings")
public class Settings extends BaseEntity {

  @NotBlank
  @Column(name = "institution_name", nullable = false, length = 160)
  private String institutionName;

  @Column(name = "allow_register_screens", nullable = false)
  private boolean allowRegisterScreens = true;

  public String getInstitutionName() {
    return institutionName;
  }

  public void setInstitutionName(String institutionName) {
    this.institutionName = institutionName;
  }

  public boolean isAllowRegisterScreens() {
    return allowRegisterScreens;
  }

  public void setAllowRegisterScreens(boolean allowRegisterScreens) {
    this.allowRegisterScreens = allowRegisterScreens;
  }
}
