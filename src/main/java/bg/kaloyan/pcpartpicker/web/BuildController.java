package bg.kaloyan.pcpartpicker.web;

import bg.kaloyan.pcpartpicker.domain.PartCategory;
import bg.kaloyan.pcpartpicker.service.BuildService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class BuildController {

    private final BuildService buildService;

    public BuildController(BuildService buildService) {
        this.buildService = buildService;
    }

    @PostMapping("/builds/items")
    public String add(
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) Long offerId,
            @RequestHeader(name = "HX-Request", required = false) String hxRequest,
            HttpSession session,
            Model model
    ) {
        if (offerId != null) {
            buildService.addOffer(session.getId(), offerId);
        } else if (productId != null) {
            buildService.addProduct(session.getId(), productId);
        } else {
            throw new IllegalArgumentException("Missing product or offer");
        }
        model.addAttribute("categories", PartCategory.values());
        model.addAttribute("buildSummary", buildService.currentSummary(session.getId()));
        if (!"true".equalsIgnoreCase(hxRequest)) {
            return "redirect:/";
        }
        return "fragments/build-panel :: buildPanel";
    }

    @PostMapping("/builds/items/remove")
    public String remove(
            @RequestParam PartCategory category,
            @RequestHeader(name = "HX-Request", required = false) String hxRequest,
            HttpSession session,
            Model model
    ) {
        buildService.removeCategory(session.getId(), category);
        model.addAttribute("categories", PartCategory.values());
        model.addAttribute("buildSummary", buildService.currentSummary(session.getId()));
        if (!"true".equalsIgnoreCase(hxRequest)) {
            return "redirect:/";
        }
        return "fragments/build-panel :: buildPanel";
    }

    @GetMapping({"/", "/list", "/list/", "/builds/current"})
    public String current(HttpSession session, Model model) {
        model.addAttribute("categories", PartCategory.values());
        model.addAttribute("buildSummary", buildService.currentSummary(session.getId()));
        model.addAttribute("readOnly", false);
        return "list";
    }

    @GetMapping("/builds/{publicId}")
    public String shared(@PathVariable String publicId, jakarta.servlet.http.HttpSession session, Model model) {
        model.addAttribute("categories", PartCategory.values());
        model.addAttribute("buildSummary", buildService.summaryByPublicId(publicId));
        model.addAttribute("readOnly", true);
        return "list";
    }

    @GetMapping("/builds/{publicId}/export/html")
    public String exportHtml(
            @PathVariable String publicId,
            jakarta.servlet.http.HttpServletResponse response,
            jakarta.servlet.http.HttpSession session,
            Model model
    ) {
        var summary = buildService.summaryByPublicId(publicId);
        model.addAttribute("buildSummary", summary);
        model.addAttribute("categories", PartCategory.values());
        
        response.setContentType("text/html; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"pc-build-" + publicId + ".html\"");
        return "export-build";
    }

    @GetMapping("/builds/{publicId}/export/pdf")
    public String exportPdf(
            @PathVariable String publicId,
            jakarta.servlet.http.HttpSession session,
            Model model
    ) {
        var summary = buildService.summaryByPublicId(publicId);
        model.addAttribute("buildSummary", summary);
        model.addAttribute("categories", PartCategory.values());
        return "print-build";
    }
}
