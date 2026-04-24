package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.domain.model.UserModel;
import com.jcaa.usersmanagement.domain.enums.UserStatus;
import com.jcaa.usersmanagement.domain.enums.UserRole;

public final class UserValidationUtils {

  private UserValidationUtils() {
    throw new IllegalStateException("Utility class");
  }

  public static boolean isUserActive(final UserModel user) {
    return user.getStatus() == UserStatus.ACTIVE;
  }

  public static boolean isAdmin(final UserModel user) {
    return user.getRole() == UserRole.ADMIN;
  }
}


