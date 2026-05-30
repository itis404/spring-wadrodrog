package ru.itis.hungryfeed.web.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.itis.hungryfeed.service.data.AccountService;
import ru.itis.hungryfeed.service.security.AuthenticationService;
import ru.itis.hungryfeed.web.form.RegistrationForm;

@Controller
@RequestMapping
@RequiredArgsConstructor
public class AuthenticationController {

    private final AccountService accountService;
    private final AuthenticationService authenticationService;

    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("registrationForm", new RegistrationForm());
        return "register";
    }

    @PostMapping("/register")
    public ModelAndView register(@Valid @ModelAttribute RegistrationForm form, BindingResult result,
                           RedirectAttributes redirectAttributes, HttpSession session) {

        ModelAndView mav;

        if (result.hasErrors()) {
            mav = new ModelAndView("register");
            mav.setStatus(HttpStatus.BAD_REQUEST);
            return mav;
        }

        if (accountService.exists(form.getUsername())) {
            mav = new ModelAndView("register");
            mav.setStatus(HttpStatus.CONFLICT);
            result.rejectValue("username", "duplicate",
                    "Аккаунт с этой электронной почтой уже существует");
            return mav;
        }

        accountService.create(form.getUsername(), form.getPassword());
        authenticationService.authenticate(session, form.getUsername(), form.getPassword());
        redirectAttributes.addFlashAttribute("success", "Аккаунт успешно зарегистрирован!");

        mav = new ModelAndView("redirect:/app");
        mav.setStatus(HttpStatus.SEE_OTHER);
        return mav;
    }
}
