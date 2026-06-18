package bg.kaloyan.pcpartpicker.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String login(jakarta.servlet.http.HttpSession session) {
        return "login";
    }
}
