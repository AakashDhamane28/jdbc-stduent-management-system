package com.sms.model;

/**
 * User roles for role-based access control.
 * - ADMIN: Full CRUD access, user management, analytics
 * - TEACHER: Read/update marks and attendance; cannot delete students or manage users
 */
public enum Role {
    ROLE_ADMIN,
    ROLE_TEACHER
}