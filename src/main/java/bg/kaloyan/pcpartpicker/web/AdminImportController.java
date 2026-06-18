package bg.kaloyan.pcpartpicker.web;

import bg.kaloyan.pcpartpicker.domain.PartCategory;
import bg.kaloyan.pcpartpicker.domain.SourceType;
import bg.kaloyan.pcpartpicker.importing.ImportService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AdminImportController {

    private final ImportService importService;

    public AdminImportController(ImportService importService) {
        this.importService = importService;
    }

    @GetMapping("/admin/imports")
    public String imports(Model model) {
        addImportModel(model);
        return "admin/imports";
    }

    @PostMapping("/admin/imports")
    public String runImport(
            @RequestParam SourceType source,
            @RequestParam PartCategory category,
            @RequestParam(defaultValue = "12") int limit,
            @RequestHeader(name = "HX-Request", required = false) String hxRequest,
            Model model
    ) {
        importService.runImport(source, category, Math.max(1, Math.min(limit, 500)));
        addImportModel(model);
        if ("true".equalsIgnoreCase(hxRequest)) {
            return "fragments/import-runs :: importRuns";
        }
        return "redirect:/admin/imports";
    }

    private void addImportModel(Model model) {
        model.addAttribute("sources", SourceType.values());
        model.addAttribute("categories", PartCategory.values());
        model.addAttribute("runs", importService.recentRuns());
    }
}
