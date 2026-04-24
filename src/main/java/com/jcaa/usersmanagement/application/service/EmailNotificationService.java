package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.out.EmailSenderPort;
import com.jcaa.usersmanagement.domain.exception.EmailSenderException;
import com.jcaa.usersmanagement.domain.model.EmailDestinationModel;
import com.jcaa.usersmanagement.domain.model.UserModel;
import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@RequiredArgsConstructor
public final class EmailNotificationService {

  private static final String SUBJECT_CREATED = "Tu cuenta ha sido creada — Gestión de Usuarios";
  private static final String SUBJECT_UPDATED =
      "Tu cuenta ha sido actualizada — Gestión de Usuarios";

  private static final String TEMPLATE_DIR = "/templates/";
  private static final String TEMPLATE_USER_CREATED = "user-created.html";
  private static final String TEMPLATE_USER_UPDATED = "user-updated.html";
  private static final String TEMPLATE_NOT_FOUND_TEMPLATE = "Template not found: %s";

  private static final String TOKEN_NAME     = "name";
  private static final String TOKEN_EMAIL    = "email";
  private static final String TOKEN_PASSWORD = "password";
  private static final String TOKEN_ROLE     = "role";
  private static final String TOKEN_STATUS   = "status";

  private final EmailSenderPort emailSenderPort;

  public void notifyUserCreated(final UserModel user, final String plainPassword) {
    final String template = loadTemplate(TEMPLATE_USER_CREATED);
    final Map<String, String> tokens = buildTokensForUserCreated(user, plainPassword);
    final String body = renderTemplate(template, tokens);
    final EmailDestinationModel destination = buildDestination(user, SUBJECT_CREATED, body);
    send(destination);
  }

  public void notifyUserUpdated(final UserModel user) {
    final String template = loadTemplate(TEMPLATE_USER_UPDATED);
    final Map<String, String> tokens = buildTokensForUserUpdated(user);
    final String body = renderTemplate(template, tokens);
    final EmailDestinationModel destination = buildDestination(user, SUBJECT_UPDATED, body);
    send(destination);
  }

  private static EmailDestinationModel buildDestination(
      final UserModel user, final String subject, final String body) {
    return new EmailDestinationModel(
        user.getEmail().value(), user.getName().value(), subject, body);
  }

  private static String renderTemplate(final String template, final Map<String, String> values) {
    String result = template;
    for (final Map.Entry<String, String> tokenEntry : values.entrySet()) {
      final String token = "{{" + tokenEntry.getKey() + "}}";
      result = result.replace(token, tokenEntry.getValue());
    }
    return result;
  }

  private void send(final EmailDestinationModel destination) {
    emailSenderPort.send(destination);
  }

  private static Map<String, String> buildTokensForUserCreated(
      final UserModel user, final String plainPassword) {
    return Map.of(
        TOKEN_NAME, user.getName().value(),
        TOKEN_EMAIL, user.getEmail().value(),
        TOKEN_PASSWORD, plainPassword,
        TOKEN_ROLE, user.getRole().name());
  }

  private static Map<String, String> buildTokensForUserUpdated(final UserModel user) {
    return Map.of(
        TOKEN_NAME, user.getName().value(),
        TOKEN_EMAIL, user.getEmail().value(),
        TOKEN_ROLE, user.getRole().name(),
        TOKEN_STATUS, user.getStatus().name());
  }

  private static String loadTemplate(final String templateName) {
    final String path = TEMPLATE_DIR + templateName;
    try (InputStream inputStream = openResourceStream(path)) {
      if (inputStream == null) {
        throw EmailSenderException.becauseSendFailed(
            new IllegalStateException(String.format(TEMPLATE_NOT_FOUND_TEMPLATE, path)));
      }
      return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
    } catch (final IOException ioException) {
      throw EmailSenderException.becauseSendFailed(ioException);
    }
  }

  private static InputStream openResourceStream(final String path) {
    return EmailNotificationService.class.getResourceAsStream(path);
  }
}
