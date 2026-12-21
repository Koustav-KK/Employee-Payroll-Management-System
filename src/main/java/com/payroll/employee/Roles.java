package com.payroll.employee;

import org.springframework.security.core.Authentication;

import java.util.Set;

public final class Roles {

    public static final Set<String> ALL = Set.of("ADMIN", "HR", "FINANCE", "EMPLOYEE");

    private Roles() {
    }

    public static boolean has(Authentication auth, String... roles) {
        if (auth == null) return false;
        for (String role : roles) {
            String wanted = "ROLE_" + role;
            boolean found = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals(wanted));
            if (found) return true;
        }
        return false;
    }
}