package com.worktrack;

import jakarta.validation.Valid;
import java.security.Principal;
import java.time.LocalDate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/companies/{companyId}/tasks")
public class TaskController {
    private final TaskRepository tasks;
    private final UserRepository users;
    private final CompanyAccess access;

    public TaskController(TaskRepository tasks, UserRepository users, CompanyAccess access) {
        this.tasks = tasks;
        this.users = users;
        this.access = access;
    }

    @GetMapping("/new")
    String create(@PathVariable Long companyId, @RequestParam(required = false) Long assignee,
                  Principal principal, Model model) {
        User me = access.me(principal);
        Company company = access.check(me, companyId);
        Long chosen = users.assignable(companyId, Role.ADMIN).stream()
                .map(User::getId).filter(id -> id.equals(assignee)).findFirst().orElse(me.getId());
        model.addAttribute("form",
                new TaskForm("", "", chosen, Status.TO_DO, Priority.MEDIUM, LocalDate.now().plusDays(7)));
        return page(me, company, null, model);
    }

    @GetMapping("/{id}")
    String edit(@PathVariable Long companyId, @PathVariable Long id, Principal principal, Model model) {
        User me = access.me(principal);
        Company company = access.check(me, companyId);
        Task t = find(companyId, id);
        model.addAttribute("form", new TaskForm(t.getTitle(), t.getDetails(), t.getAssignee().getId(),
                t.getStatus(), t.getPriority(), t.getDue()));
        return page(me, company, id, model);
    }

    @PostMapping("/new")
    String saveNew(@PathVariable Long companyId, @Valid @ModelAttribute("form") TaskForm form,
                   BindingResult errors, Principal principal, Model model, RedirectAttributes flash) {
        User me = access.me(principal);
        Company company = access.check(me, companyId);
        if (errors.hasErrors()) return page(me, company, null, model);
        Task task = new Task();
        task.setCompany(company);
        return save(task, form, company, flash);
    }

    @PostMapping("/{id}")
    String saveExisting(@PathVariable Long companyId, @PathVariable Long id,
                        @Valid @ModelAttribute("form") TaskForm form, BindingResult errors,
                        Principal principal, Model model, RedirectAttributes flash) {
        User me = access.me(principal);
        Company company = access.check(me, companyId);
        if (me.getRole() == Role.EMPLOYEE) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        Task task = find(companyId, id);
        if (errors.hasErrors()) return page(me, company, id, model);
        return save(task, form, company, flash);
    }

    @PostMapping("/{id}/status")
    String move(@PathVariable Long companyId, @PathVariable Long id, @RequestParam Status status,
                Principal principal) {
        User me = access.me(principal);
        access.check(me, companyId);
        Task task = find(companyId, id);
        if (me.getRole() == Role.EMPLOYEE && !task.getAssignee().getId().equals(me.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        task.setStatus(status);
        tasks.save(task);
        return board(companyId);
    }

    @PostMapping("/{id}/delete")
    String delete(@PathVariable Long companyId, @PathVariable Long id, Principal principal,
                  RedirectAttributes flash) {
        access.check(access.me(principal), companyId);
        tasks.delete(find(companyId, id));
        flash.addFlashAttribute("message", "Task deleted.");
        return board(companyId);
    }

    private String save(Task task, TaskForm f, Company company, RedirectAttributes flash) {
        User assignee = users.assignable(company.getId(), Role.ADMIN).stream()
                .filter(u -> u.getId().equals(f.getAssigneeId()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST));
        task.update(f.getTitle().trim(), f.getDetails(), assignee, f.getStatus(), f.getPriority(), f.getDue());
        tasks.save(task);
        flash.addFlashAttribute("message", "Task saved.");
        return board(company.getId());
    }

    private String page(User me, Company company, Long id, Model model) {
        model.addAttribute("me", me);
        model.addAttribute("company", company);
        model.addAttribute("taskId", id);
        model.addAttribute("people", users.assignable(company.getId(), Role.ADMIN));
        model.addAttribute("statuses", Status.values());
        model.addAttribute("priorities", Priority.values());
        return "task";
    }

    /** Only finds a task if it belongs to this company, so ids from other companies are refused. */
    private Task find(Long companyId, Long id) {
        Task task = tasks.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (task.getCompany() == null || !task.getCompany().getId().equals(companyId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return task;
    }

    private String board(Long companyId) {
        return "redirect:/companies/" + companyId + "/board";
    }
}