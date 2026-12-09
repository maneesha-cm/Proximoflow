package com.worktrack;

import java.security.Principal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class UserController {
    private final UserRepository users;
    private final CompanyRepository companies;
    private final PasswordEncoder encoder;

    public UserController(UserRepository users, CompanyRepository companies, PasswordEncoder encoder) {
        this.users = users;
        this.companies = companies;
        this.encoder = encoder;
    }

    @GetMapping("/users")
    String list(Principal principal, Model model) {
        model.addAttribute("me", current(principal));
        model.addAttribute("people", users.findAll());
        model.addAttribute("companies", companies.findAllByOrderByNameAsc());
        model.addAttribute("roles", Role.values());
        return "users";
    }

    @PostMapping("/users")
    String add(@RequestParam String name, @RequestParam String username, @RequestParam String password,
               @RequestParam Role role, @RequestParam(required = false) Long companyId,
               RedirectAttributes flash) {
        Company company = pick(role, companyId);
        String message = "Employee added.";
        if (name.isBlank() || name.length() > 100 || username.isBlank() || username.length() > 50 || !strong(password)) {
            message = "Fill in every field. Passwords need 10 to 72 characters.";
        } else if (role != Role.ADMIN && company == null) {
            message = "Choose a company for this person.";
        } else if (users.findByUsernameIgnoreCase(username.trim()).isPresent()) {
            message = "That username is already used.";
        } else {
            users.save(new User(username.trim(), name.trim(), encoder.encode(password), role, company));
        }
        flash.addFlashAttribute("message", message);
        return "redirect:/users";
    }

    @PostMapping("/users/{id}")
    String update(@PathVariable Long id, @RequestParam Role role,
                  @RequestParam(required = false) Long companyId,
                  @RequestParam(defaultValue = "false") boolean active,
                  Principal principal, RedirectAttributes flash) {
        User user = users.findById(id).orElseThrow();
        Company company = pick(role, companyId);
        if (user.getId().equals(current(principal).getId())) {
            flash.addFlashAttribute("message", "You can't change your own access.");
        } else if (role != Role.ADMIN && company == null) {
            flash.addFlashAttribute("message", "Choose a company for this person.");
        } else {
            user.setRole(role);
            user.setCompany(company);
            user.setActive(active);
            users.save(user);
            flash.addFlashAttribute("message", "Account updated.");
        }
        return "redirect:/users";
    }

    @GetMapping("/password")
    String passwordPage(Principal principal, Model model) {
        model.addAttribute("me", current(principal));
        return "password";
    }

    @PostMapping("/password")
    String changePassword(@RequestParam String oldPassword, @RequestParam String newPassword,
                          Principal principal, RedirectAttributes flash) {
        User me = current(principal);
        if (!encoder.matches(oldPassword, me.getPassword()) || !strong(newPassword)) {
            flash.addFlashAttribute("message", "Check your current password. The new one needs 10 to 72 characters.");
            return "redirect:/password";
        }
        me.setPassword(encoder.encode(newPassword));
        users.save(me);
        flash.addFlashAttribute("message", "Password changed.");
        return "redirect:/";
    }

    /** Admins belong to no single company. Everyone else needs one. */
    private Company pick(Role role, Long companyId) {
        if (role == Role.ADMIN || companyId == null) return null;
        return companies.findById(companyId).orElse(null);
    }

    private boolean strong(String password) {
        return password.length() >= 10 && password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length <= 72;
    }

    private User current(Principal principal) {
        return users.findByUsernameIgnoreCase(principal.getName()).orElseThrow();
    }
}