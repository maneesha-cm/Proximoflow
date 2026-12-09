package com.worktrack;

import java.security.Principal;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PageController {
    private final TaskRepository tasks;
    private final CompanyAccess access;

    public PageController(TaskRepository tasks, CompanyAccess access) {
        this.tasks = tasks;
        this.access = access;
    }

    /** After login: admins pick a company; everyone else goes straight to their own company. */
    @GetMapping("/")
    String home(Principal principal, Model model) {
        User me = access.me(principal);
        if (me.getRole() == Role.ADMIN) return "redirect:/companies";
        if (me.getCompany() == null) {
            model.addAttribute("me", me);
            return "nocompany";
        }
        return "redirect:/companies/" + me.getCompany().getId();
    }

    @GetMapping("/login")
    String login() { return "login"; }

    @GetMapping("/companies/{companyId}/board")
    String board(@PathVariable Long companyId, @RequestParam(defaultValue = "") String q,
                 Principal principal, Model model) {
        User me = access.me(principal);
        Company company = access.check(me, companyId);
        String search = q.trim().toLowerCase(Locale.ROOT);
        model.addAttribute("tasks", tasks.findByCompanyIdOrderByDueAsc(companyId).stream()
                .filter(t -> t.getTitle().toLowerCase(Locale.ROOT).contains(search))
                .toList());
        model.addAttribute("statuses", Status.values());
        model.addAttribute("me", me);
        model.addAttribute("company", company);
        model.addAttribute("q", q);
        return "board";
    }

    @GetMapping("/companies/{companyId}/dashboard")
    String dashboard(@PathVariable Long companyId, Principal principal, Model model) {
        User me = access.me(principal);
        Company company = access.check(me, companyId);
        List<Task> all = tasks.findByCompanyIdOrderByDueAsc(companyId);
        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (Status s : Status.values()) {
            byStatus.put(s.getLabel(), all.stream().filter(t -> t.getStatus() == s).count());
        }
        model.addAttribute("me", me);
        model.addAttribute("company", company);
        model.addAttribute("total", all.size());
        model.addAttribute("byStatus", byStatus);
        model.addAttribute("overdue", all.stream().filter(Task::isOverdue).toList());
        return "dashboard";
    }
}