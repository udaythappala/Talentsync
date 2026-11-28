package com.talentsync.auth.security;
public record AuthenticatedUser(long userId,String email,String role) {}
