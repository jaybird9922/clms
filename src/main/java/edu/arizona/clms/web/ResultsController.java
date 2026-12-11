/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.web;

import edu.arizona.clms.model.UserAccount;
import edu.arizona.clms.service.AccessPolicy;
import edu.arizona.clms.service.Permission;
import edu.arizona.clms.service.TestOrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** SRS 6.3.5: import the analyzer's .txt result file. */
@Controller
@RequestMapping("/results")
public class ResultsController {

    private final TestOrderService tests;
    private final AccessPolicy access;

    public ResultsController(TestOrderService tests, AccessPolicy access) {
        this.tests = tests;
        this.access = access;
    }

    @GetMapping
    public String page(@RequestAttribute("currentUser") UserAccount me,
                       @RequestParam(required = false) Boolean sample, Model model) {
        access.require(me, Permission.IMPORT_RESULTS);
        addLists(model);
        if (Boolean.TRUE.equals(sample)) model.addAttribute("text", tests.sampleFile());
        return "results/import";
    }

    @PostMapping("/import")
    public String importFile(@RequestAttribute("currentUser") UserAccount me,
                             @RequestParam(required = false) String text,
                             @RequestParam(required = false) MultipartFile file,
                             Model model) throws IOException {
        access.require(me, Permission.IMPORT_RESULTS);
        String content = text;
        if (file != null && !file.isEmpty()) content = new String(file.getBytes(), StandardCharsets.UTF_8);
        model.addAttribute("summary", tests.importResults(content, me));
        addLists(model);
        return "results/import";
    }

    private void addLists(Model model) {
        model.addAttribute("waiting", tests.waitingForResults());
        model.addAttribute("toValidate", tests.waitingForValidation());
    }
}
