package com.example.demo;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;

@Controller
public class AuthController {

    private final UserRepository repo;

    public AuthController(UserRepository repo){
        this.repo = repo;
    }

    @GetMapping("/")
    public String home(){ return "login"; }

    @GetMapping("/register")
    public String reg(){ return "register"; }

    @PostMapping("/register")
    public String registerSubmit(
            @RequestParam String name,
            @RequestParam String phone,
            @RequestParam String email,
            @RequestParam String password,
            Model model
    ){
        if(repo.findByEmail(email).isPresent()){
            model.addAttribute("error","Email already registered");
            return "register";
        }
        repo.save(new User(name,phone,email,password,"/images/profile.jpg"));
        model.addAttribute("msg","Registration done, please login");
        return "login";
    }

    @PostMapping("/login")
    public String login(
            @RequestParam String email,
            @RequestParam String password,
            Model model,
            HttpSession session
    ){
        Optional<User> u = repo.findByEmail(email);
        if(u.isPresent() && u.get().getPassword().equals(password)){
            session.setAttribute("userId",u.get().getId());
            return "redirect:/dashboard";
        }
        model.addAttribute("error","Invalid Credentials");
        return "login";
    }

    @GetMapping("/dashboard")
    public String dash(Model model,HttpSession s){
        Long uid = (Long)s.getAttribute("userId");
        if(uid==null) return "redirect:/";

        User u = repo.findById(uid).orElse(null);
        model.addAttribute("user",u);
        return "dashboard";
    }

    @GetMapping("/logout")
    public String logout(HttpSession s){
        s.invalidate();
        return "redirect:/";
    }
}