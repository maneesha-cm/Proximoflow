package com.worktrack;

import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/** Decides who may open which company. Every company page asks this first. */
@Component
public class CompanyAccess {
    private final UserRepository users;
    private final CompanyRepository companies;

    public CompanyAccess(UserRepository users, CompanyRepository companies) {
        this.users = users;
        this.companies = companies;
    }

    public User me(Principal principal) {
        return users.findByUsernameIgnoreCase(principal.getName()).orElseThrow();
    }

    /** Returns the company, or stops with an error if this person may not open it. */
    public Company check(User me, Long companyId) {
        Company company = companies.findById(companyId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        boolean member = me.getRole() == Role.ADMIN
                || (me.getCompany() != null && me.getCompany().getId().equals(companyId));
        if (!member) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return company;
    }
}