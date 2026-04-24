package com.jcaa.usersmanagement.domain.exception;

public final class InvalidUserEmailException extends DomainException {

  private static final String USER_EMAIL_EMPTY_MESSAGE = "The user email must not be empty.";
  private static final String USER_EMAIL_INVALID_FORMAT_TEMPLATE = "The user email format is invalid: '%s'.";

  private InvalidUserEmailException(final String message) {
    super(message);
  }

  public static InvalidUserEmailException becauseValueIsEmpty() {
    return new InvalidUserEmailException(USER_EMAIL_EMPTY_MESSAGE);
  }

  public static InvalidUserEmailException becauseFormatIsInvalid(final String email) {
    return new InvalidUserEmailException(String.format(USER_EMAIL_INVALID_FORMAT_TEMPLATE, email));
  }
}
