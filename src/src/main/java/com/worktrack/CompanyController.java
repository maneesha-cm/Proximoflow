package com.worktrack;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class CompanyController {
    private final CompanyRepository companies;
    private final TaskRepository tasks;
    private final UserRepository users;
    private final CompanyAccess access;

    public CompanyController(CompanyRepository companies, TaskRepository tasks,
                             UserRepository users, CompanyAccess access) {
        this.companies = companies;
        this.tasks = tasks;
        this.users = users;
        this.access = access;
    }

    /** The page of company name cards. Only admins use it. */
    @GetMapping("/companies")
    String list(Principal principal, Model model) {
        User me = access.me(principal);
        if (me.getRole() != Role.ADMIN) return "redirect:/";
        List<Company> all = companies.findAllByOrderByNameAsc();
        Map<Long, Long> open = new HashMap<>();
        for (Company c : all) {
            open.put(c.getId(), tasks.countByCompanyIdAndStatusNot(c.getId(), Status.DONE));
        }
        model.addAttribute("me", me);
        model.addAttribute("companies", all);
        model.addAttribute("open", open);
        return "companies";
    }

    /** One company's start page, with an icon for each tool. */
    @GetMapping("/companies/{companyId}")
    String home(@PathVariable Long companyId, Principal principal, Model model) {
        User me = access.me(principal);
        Company company = access.check(me, companyId);
        List<Task> all = tasks.findByCompanyIdOrderByDueAsc(companyId);
        model.addAttribute("me", me);
        model.addAttribute("company", company);
        model.addAttribute("openCount", all.stream().filter(t -> t.getStatus() != Status.DONE).count());
        model.addAttribute("overdueCount", all.stream().filter(Task::isOverdue).count());
        model.addAttribute("staffCount", users.findByActiveTrueAndCompanyIdOrderByName(companyId).size());
        return "company";
    }

    @GetMapping("/companies/{companyId}/employees")
    String employees(@PathVariable Long companyId, Principal principal, Model model) {
        User me = access.me(principal);
        Company company = access.check(me, companyId);
        Map<Long, Long> open = tasks.findByCompanyIdOrderByDueAsc(companyId).stream()
                .filter(t -> t.getStatus() != Status.DONE)
                .collect(Collectors.groupingBy(t -> t.getAssignee().getId(), Collectors.counting()));
        model.addAttribute("me", me);
        model.addAttribute("company", company);
        model.addAttribute("staff", users.findByActiveTrueAndCompanyIdOrderByName(companyId));
        model.addAttribute("open", open);
        return "employees";
    }
}