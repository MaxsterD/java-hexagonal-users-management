package com.jcaa.usersmanagement.domain.valueobject;

import com.jcaa.usersmanagement.domain.exception.InvalidUserIdException;
import java.util.Objects;

public record UserId(String value) {

  private static final String USER_ID_CANNOT_BE_NULL_MESSAGE = "UserId cannot be null";

  public UserId {
    Objects.requireNonNull(value, USER_ID_CANNOT_BE_NULL_MESSAGE);
    final String normalizedValue = value.trim();
    validateNotEmpty(normalizedValue);
    // asigna el valor normalizado al componente
    value = normalizedValue;
  }

  private static void validateNotEmpty(final String normalizedValue) {
    if (normalizedValue.isEmpty()) {
      throw InvalidUserIdException.becauseValueIsEmpty();
    }
  }

  @Override
  public String toString() {
    return value;
  }
}
