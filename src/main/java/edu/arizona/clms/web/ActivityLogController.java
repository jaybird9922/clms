/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.web;

import edu.arizona.clms.model.UserAccount;
import edu.arizona.clms.service.AccessPolicy;
import edu.arizona.clms.service.ActivityLogService;
import edu.arizona.clms.service.Permission;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;

/** Shows the most recent activity log entries to users allowed to view them. */
@Controller
public class ActivityLogController {

    private final ActivityLogService log;
    private final AccessPolicy access;

    public ActivityLogController(ActivityLogService log, AccessPolicy access) {
        this.log = log;
        this.access = access;
    }

    @GetMapping("/activity")
    public String list(@RequestAttribute("currentUser") UserAccount me, Model model) {
        access.require(me, Permission.VIEW_ACTIVITY_LOG);
        model.addAttribute("entries", log.recent());
        return "activity/list";
    }
}
