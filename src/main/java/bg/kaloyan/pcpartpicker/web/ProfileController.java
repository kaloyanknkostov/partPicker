package bg.kaloyan.pcpartpicker.web;

import bg.kaloyan.pcpartpicker.domain.PartCategory;
import bg.kaloyan.pcpartpicker.service.BuildService;
import bg.kaloyan.pcpartpicker.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ProfileController {

    private final BuildService buildService;
    private final UserService userService;

    public ProfileController(BuildService buildService, UserService userService) {
        this.buildService = buildService;
        this.userService = userService;
    }

    @GetMapping("/profile")
    public String profile(
            @AuthenticationPrincipal UserDetails userDetails,
            Model model
    ) {
        var user = userService.findByEmail(userDetails.getUsername());
        model.addAttribute("user", user);
        model.addAttribute("savedBuilds", buildService.userBuilds(user.getId()));
        model.addAttribute("categories", PartCategory.values());
        return "profile";
    }

    @PostMapping("/profile/builds/save")
    public String saveBuild(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam String buildName,
            jakarta.servlet.http.HttpSession session
    ) {
        var user = userService.findByEmail(userDetails.getUsername());
        buildService.saveCurrentBuildForUser(session.getId(), user, buildName);
        return "redirect:/profile";
    }

    @PostMapping("/profile/builds/{publicId}/delete")
    public String deleteBuild(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String publicId
    ) {
        var user = userService.findByEmail(userDetails.getUsername());
        buildService.deleteUserBuild(user.getId(), publicId);
        return "redirect:/profile";
    }

    @PostMapping("/profile/builds/{publicId}/load")
    public String loadBuild(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String publicId,
            jakarta.servlet.http.HttpSession session
    ) {
        var user = userService.findByEmail(userDetails.getUsername());
        buildService.loadBuildToSession(user.getId(), publicId, session.getId());
        return "redirect:/list";
    }
}
