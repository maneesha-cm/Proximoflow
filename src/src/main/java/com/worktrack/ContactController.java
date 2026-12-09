package com.worktrack;

import jakarta.validation.Valid;
import java.security.Principal;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/companies/{companyId}/contacts")
public class ContactController {
    private final ContactRepository contacts;
    private final UserRepository users;
    private final CompanyAccess access;

    public ContactController(ContactRepository contacts, UserRepository users, CompanyAccess access) {
        this.contacts = contacts;
        this.users = users;
        this.access = access;
    }

    @GetMapping
    String list(@PathVariable Long companyId, @RequestParam(defaultValue = "") String q,
                @RequestParam(required = false) ContactStage stage, Principal principal, Model model) {
        User me = access.me(principal);
        Company company = access.check(me, companyId);
        String search = q.trim().toLowerCase(Locale.ROOT);
        model.addAttribute("me", me);
        model.addAttribute("company", company);
        model.addAttribute("q", q);
        model.addAttribute("stage", stage);
        model.addAttribute("stages", ContactStage.values());
        model.addAttribute("contacts", contacts.findByCompanyIdOrderByNameAsc(companyId).stream()
                .filter(c -> stage == null || c.getStage() == stage)
                .filter(c -> (c.getName() + " " + nz(c.getOrganisation()) + " " + nz(c.getPhone()) + " " + nz(c.getEmail()))
                        .toLowerCase(Locale.ROOT).contains(search))
                .toList());
        return "contacts";
    }

    @GetMapping("/new")
    String create(@PathVariable Long companyId, Principal principal, Model model) {
        User me = access.me(principal);
        Company company = access.check(me, companyId);
        ContactForm form = new ContactForm();
        form.setOwnerId(me.getId());
        model.addAttribute("form", form);
        return page(me, company, null, model);
    }

    @GetMapping("/{id}")
    String edit(@PathVariable Long companyId, @PathVariable Long id, Principal principal, Model model) {
        User me = access.me(principal);
        Company company = access.check(me, companyId);
        Contact c = find(companyId, id);
        model.addAttribute("form", new ContactForm(c.getName(), c.getOrganisation(), c.getPhone(), c.getEmail(),
                c.getNotes(), c.getOwner() == null ? null : c.getOwner().getId(), c.getSource(), c.getStage()));
        return page(me, company, id, model);
    }

    @PostMapping("/new")
    String saveNew(@PathVariable Long companyId, @Valid @ModelAttribute("form") ContactForm form,
                   BindingResult errors, Principal principal, Model model, RedirectAttributes flash) {
        User me = access.me(principal);
        Company company = access.check(me, companyId);
        if (errors.hasErrors()) return page(me, company, null, model);
        return save(new Contact(company), form, companyId, flash);
    }

    @PostMapping("/{id}")
    String saveExisting(@PathVariable Long companyId, @PathVariable Long id,
                        @Valid @ModelAttribute("form") ContactForm form, BindingResult errors,
                        Principal principal, Model model, RedirectAttributes flash) {
        User me = access.me(principal);
        Company company = access.check(me, companyId);
        Contact contact = find(companyId, id);
        if (errors.hasErrors()) return page(me, company, id, model);
        return save(contact, form, companyId, flash);
    }

    @PostMapping("/{id}/delete")
    String delete(@PathVariable Long companyId, @PathVariable Long id, Principal principal,
                  RedirectAttributes flash) {
        User me = access.me(principal);
        access.check(me, companyId);
        if (me.getRole() == Role.EMPLOYEE) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        contacts.delete(find(companyId, id));
        flash.addFlashAttribute("message", "Contact deleted.");
        return back(companyId);
    }

    private String save(Contact c, ContactForm f, Long companyId, RedirectAttributes flash) {
        User owner = null;
        if (f.getOwnerId() != null) {
            owner = users.assignable(companyId, Role.ADMIN).stream()
                    .filter(u -> u.getId().equals(f.getOwnerId())).findFirst()
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST));
        }
        c.update(f.getName().trim(), clean(f.getOrganisation()), clean(f.getPhone()),
                clean(f.getEmail()), clean(f.getNotes()), owner, f.getSource(), f.getStage());
        contacts.save(c);
        flash.addFlashAttribute("message", "Contact saved.");
        return back(companyId);
    }

    private String page(User me, Company company, Long id, Model model) {
        model.addAttribute("me", me);
        model.addAttribute("company", company);
        model.addAttribute("contactId", id);
        model.addAttribute("people", users.assignable(company.getId(), Role.ADMIN));
        model.addAttribute("stages", ContactStage.values());
        model.addAttribute("sources", LeadSource.values());
        return "contact";
    }

    /** Only finds a contact that belongs to this company. */
    private Contact find(Long companyId, Long id) {
        Contact c = contacts.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!c.getCompany().getId().equals(companyId)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return c;
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private String nz(String value) { return value == null ? "" : value; }

    private String back(Long companyId) { return "redirect:/companies/" + companyId + "/contacts"; }
}