package com.waguri.study_auth.validation;


import com.waguri.study_auth.entity.Role;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class RoleSubsetValidator implements ConstraintValidator<ValidationRole, Role>{
     @Override
     public boolean isValid(Role value, ConstraintValidatorContext context) {
          return value != null && (value == Role.ADMIN || value == Role.USER);
     }
}
