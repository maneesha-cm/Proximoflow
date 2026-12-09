package com.worktrack;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/companies/{companyId}/salary")
public class SalaryController {
    private static final BigDecimal LIMIT = new BigDecimal("10000000");

    private final SalaryRepository salaries;
    private final UserRepository users;
    private final CompanyAccess access;

    public SalaryController(SalaryRepository salaries, UserRepository users, CompanyAccess access) {
        this.salaries = salaries;
        this.users = users;
        this.access = access;
    }

    /** Managers and admins see everyone in the company. An employee sees only their own pay. */
    @GetMapping
    String page(@PathVariable Long companyId, @RequestParam(required = false) String month,
                Principal principal, Model model) {
        User me = access.me(principal);
        Company company = access.check(me, companyId);
        boolean manager = me.getRole() != Role.EMPLOYEE;
        YearMonth shown = parse(month);
        model.addAttribute("me", me);
        model.addAttribute("company", company);
        model.addAttribute("manager", manager);
        model.addAttribute("month", shown.toString());
        if (manager) {
            List<Salary> list = salaries.findByCompanyIdAndPeriod(companyId, shown.toString());
            Map<Long, Salary> byUser = new HashMap<>();
            BigDecimal total = BigDecimal.ZERO;
            BigDecimal basic = BigDecimal.ZERO;
            BigDecimal bonus = BigDecimal.ZERO;
            BigDecimal deductions = BigDecimal.ZERO;
            for (Salary s : list) {
                byUser.put(s.getUser().getId(), s);
                total = total.add(s.getNet());
                basic = basic.add(s.getBasic());
                bonus = bonus.add(s.getBonus());
                deductions = deductions.add(s.getDeductions());
            }
            model.addAttribute("totalBasic", basic);
            model.addAttribute("totalBonus", bonus);
            model.addAttribute("totalDeductions", deductions);
            model.addAttribute("staff", users.findByActiveTrueAndCompanyIdOrderByName(companyId));
            model.addAttribute("slips", byUser);
            model.addAttribute("total", total);
        } else {
            model.addAttribute("mine", salaries.findByUserIdAndCompanyIdOrderByPeriodDesc(me.getId(), companyId));
        }
        return "salary";
    }

    @PostMapping
    String save(@PathVariable Long companyId, @RequestParam Long userId, @RequestParam String period,
                @RequestParam BigDecimal basic, @RequestParam BigDecimal bonus,
                @RequestParam BigDecimal deductions, @RequestParam(defaultValue = "false") boolean paid,
                @RequestParam(defaultValue = "") String note, Principal principal, RedirectAttributes flash) {
        User me = access.me(principal);
        Company company = access.check(me, companyId);
        if (me.getRole() == Role.EMPLOYEE) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        User person = users.findByActiveTrueAndCompanyIdOrderByName(companyId).stream()
                .filter(u -> u.getId().equals(userId)).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST));
        YearMonth month = parse(period);
        if (!ok(basic) || !ok(bonus) || !ok(deductions) || note.length() > 200) {
            flash.addFlashAttribute("message", "Amounts must be between 0 and 1,00,00,000.");
        } else {
            Salary s = salaries.findByUserIdAndPeriod(person.getId(), month.toString())
                    .orElseGet(() -> new Salary(person, company, month.toString()));
            s.update(basic, bonus, deductions, paid, note.trim());
            salaries.save(s);
            flash.addFlashAttribute("message", "Salary saved for " + person.getName() + ".");
        }
        return "redirect:/companies/" + companyId + "/salary?month=" + month;
    }

    private boolean ok(BigDecimal amount) {
        return amount.signum() >= 0 && amount.compareTo(LIMIT) <= 0;
    }

    private YearMonth parse(String month) {
        try {
            return month == null ? YearMonth.now(ZoneId.of("Asia/Kolkata")) : YearMonth.parse(month);
        } catch (RuntimeException e) {
            return YearMonth.now(ZoneId.of("Asia/Kolkata"));
        }
    }
}