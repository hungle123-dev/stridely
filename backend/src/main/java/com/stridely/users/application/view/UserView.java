package com.stridely.users.application.view;

import java.util.UUID;

/** @param role {@code CUSTOMER} hoặc {@code ADMIN} */
public record UserView(UUID id, String email, String fullName, String role) {}
