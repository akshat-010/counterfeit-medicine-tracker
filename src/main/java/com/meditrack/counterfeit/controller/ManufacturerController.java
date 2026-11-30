package com.meditrack.counterfeit.controller;

import com.meditrack.counterfeit.model.Manufacturer;
import com.meditrack.counterfeit.model.LoginDto;
import com.meditrack.counterfeit.repository.ManufacturerRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/manufacturer")
public class ManufacturerController {

    private final ManufacturerRepository manufacturerRepository;

    // Spring Boot automatically injects your Manufacturer database repository here
    public ManufacturerController(ManufacturerRepository manufacturerRepository) {
        this.manufacturerRepository = manufacturerRepository;
    }

    /**
     * 1. Serves the registration form page to the user.
     */
    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("manufacturer", new Manufacturer());
        return "manufacturer/register";
    }

    /**
     * 2. Handles form submission, assigns the auto-incremented database ID,
     * and redirects to the landing success view.
     */
    @PostMapping("/register")
    public String handleRegistration(Manufacturer manufacturer, RedirectAttributes redirectAttributes) {
        // Persist the manufacturer record to generate the unique numeric ID
        Manufacturer savedManufacturer = manufacturerRepository.save(manufacturer);

        // Fetch the visually formatted corporate ID (e.g., MFG-0001) using your model method
        String companyDisplayId = savedManufacturer.getDisplayId();

        // Pass the generated details safely across the redirect block
        redirectAttributes.addFlashAttribute("successMessage", "Account created successfully!");
        redirectAttributes.addFlashAttribute("assignedId", companyDisplayId);
        redirectAttributes.addFlashAttribute("companyName", savedManufacturer.getCompanyName());

        return "redirect:/manufacturer/registration-success";
    }

    /**
     * 3. Displays the successful node registration dashboard screen.
     */
    @GetMapping("/registration-success")
    public String showSuccessPage() {
        return "manufacturer/registration-success";
    }

    /**
     * 4. Serves the corporate node login dashboard screen.
     */
    @GetMapping("/login")
    public String showLoginForm(Model model) {
        model.addAttribute("loginDto", new LoginDto());
        return "manufacturer/login";
    }

    /**
     * 5. Validates login credentials and starts a private browser session.
     */
    @PostMapping("/login")
    public String handleLogin(LoginDto loginDto, HttpSession session, RedirectAttributes redirectAttributes) {
        Optional<Manufacturer> mfgOpt = manufacturerRepository.findByUsername(loginDto.getUsername());

        // Simple plain-text password verification check for university timeline execution speed
        if (mfgOpt.isPresent() && mfgOpt.get().getPassword().equals(loginDto.getPassword())) {
            // Save the logged-in manufacturer data directly into the HTTP session state container
            session.setAttribute("loggedInManufacturer", mfgOpt.get());
            return "redirect:/medicine/dashboard";
        }

        redirectAttributes.addFlashAttribute("errorMessage", "Invalid corporate username or password credentials!");
        return "redirect:/manufacturer/login";
    }

    /**
     * 6. Log out route that clears active user sessions.
     */
    @GetMapping("/logout")
    public String handleLogout(HttpSession session) {
        session.invalidate(); // Destroy active session instantly
        return "redirect:/manufacturer/login";
    }
}
