package com.worktrack;

import java.security.Principal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/companies/{companyId}/attendance")
public class AttendanceController {
    /** All times are Indian Standard Time, whatever the server's own clock says. */
    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");

    private final AttendanceRepository records;
    private final UserRepository users;
    private final CompanyAccess access;

    public AttendanceController(AttendanceRepository records, UserRepository users, CompanyAccess access) {
        this.records = records;
        this.users = users;
        this.access = access;
    }

    @GetMapping
    String page(@PathVariable Long companyId, @RequestParam(required = false) String month,
                Principal principal, Model model) {
        User me = access.me(principal);
        Company company = access.check(me, companyId);
        YearMonth shown = parse(month);
        boolean manager = me.getRole() != Role.EMPLOYEE;
        LocalDate from = shown.atDay(1);
        LocalDate to = shown.atEndOfMonth();
        List<Attendance> list = manager
                ? records.findByCompanyIdAndDayBetween(companyId, from, to)
                : records.findByUserIdAndDayBetween(me.getId(), from, to);
        list = list.stream()
                .sorted(Comparator.comparing(Attendance::getDay).reversed()
                        .thenComparing(a -> a.getUser().getName()))
                .toList();
        Map<Long, Long> days = list.stream().filter(a -> a.getCheckIn() != null)
                .collect(Collectors.groupingBy(a -> a.getUser().getId(), Collectors.counting()));
        LocalDate today = LocalDate.now(IST);
        boolean canCheck = me.getRole() != Role.ADMIN;
        List<User> staff = users.findByActiveTrueAndCompanyIdOrderByName(companyId);
        Map<Long, Map<Integer, Attendance>> grid = new HashMap<>();
        for (Attendance a : list) {
            if (a.getCheckIn() != null) {
                grid.computeIfAbsent(a.getUser().getId(), k -> new HashMap<>()).put(a.getDay().getDayOfMonth(), a);
            }
        }
        Set<Integer> sundays = new HashSet<>();
        for (int d = 1; d <= shown.lengthOfMonth(); d++) {
            if (shown.atDay(d).getDayOfWeek() == DayOfWeek.SUNDAY) sundays.add(d);
        }
        model.addAttribute("rows", manager ? staff : List.of(me));
        model.addAttribute("grid", grid);
        model.addAttribute("sundays", sundays);
        model.addAttribute("daysInMonth", shown.lengthOfMonth());
        model.addAttribute("todayDay", YearMonth.from(today).equals(shown) ? today.getDayOfMonth() : 0);
        model.addAttribute("me", me);
        model.addAttribute("company", company);
        model.addAttribute("month", shown.toString());
        model.addAttribute("manager", manager);
        model.addAttribute("canCheck", canCheck);
        model.addAttribute("today", today);
        model.addAttribute("todayRecord", canCheck ? records.findByUserIdAndDay(me.getId(), today).orElse(null) : null);
        model.addAttribute("records", list);
        model.addAttribute("days", days);
        model.addAttribute("staff", staff);
        return "attendance";
    }

    @PostMapping("/checkin")
    String checkIn(@PathVariable Long companyId, Principal principal, RedirectAttributes flash) {
        User me = access.me(principal);
        Company company = access.check(me, companyId);
        if (me.getRole() == Role.ADMIN) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        LocalDate today = LocalDate.now(IST);
        if (records.findByUserIdAndDay(me.getId(), today).isPresent()) {
            flash.addFlashAttribute("message", "You have already checked in today.");
        } else {
            Attendance a = new Attendance(me, company, today);
            a.setCheckIn(LocalTime.now(IST).withSecond(0).withNano(0));
            records.save(a);
            flash.addFlashAttribute("message", "Checked in. Have a good day!");
        }
        return back(companyId);
    }

    @PostMapping("/checkout")
    String checkOut(@PathVariable Long companyId, Principal principal, RedirectAttributes flash) {
        User me = access.me(principal);
        access.check(me, companyId);
        if (me.getRole() == Role.ADMIN) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        Attendance a = records.findByUserIdAndDay(me.getId(), LocalDate.now(IST)).orElse(null);
        if (a == null || a.getCheckIn() == null) {
            flash.addFlashAttribute("message", "Check in first.");
        } else if (a.getCheckOut() != null) {
            flash.addFlashAttribute("message", "You have already checked out today.");
        } else {
            a.setCheckOut(LocalTime.now(IST).withSecond(0).withNano(0));
            records.save(a);
            flash.addFlashAttribute("message", "Checked out. See you tomorrow!");
        }
        return back(companyId);
    }

    /** Managers and admins fix a day's times for someone in this company. */
    @PostMapping("/correct")
    String correct(@PathVariable Long companyId, @RequestParam Long userId,
                   @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate day,
                   @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime checkIn,
                   @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime checkOut,
                   Principal principal, RedirectAttributes flash) {
        User me = access.me(principal);
        Company company = access.check(me, companyId);
        if (me.getRole() == Role.EMPLOYEE) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        User person = users.findByActiveTrueAndCompanyIdOrderByName(companyId).stream()
                .filter(u -> u.getId().equals(userId)).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST));
        if (day.isAfter(LocalDate.now(IST))) {
            flash.addFlashAttribute("message", "You can't record a future day.");
        } else if (checkIn != null && checkOut != null && checkOut.isBefore(checkIn)) {
            flash.addFlashAttribute("message", "Check-out must be after check-in.");
        } else {
            Attendance a = records.findByUserIdAndDay(person.getId(), day)
                    .orElseGet(() -> new Attendance(person, company, day));
            a.setCheckIn(checkIn);
            a.setCheckOut(checkOut);
            records.save(a);
            flash.addFlashAttribute("message", "Attendance saved for " + person.getName() + ".");
        }
        return back(companyId);
    }

    private YearMonth parse(String month) {
        try {
            return month == null ? YearMonth.now(IST) : YearMonth.parse(month);
        } catch (RuntimeException e) {
            return YearMonth.now(IST);
        }
    }

    private String back(Long companyId) {
        return "redirect:/companies/" + companyId + "/attendance";
    }
}