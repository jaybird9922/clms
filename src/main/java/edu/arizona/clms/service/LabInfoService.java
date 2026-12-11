/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.service;

import edu.arizona.clms.model.LabInfo;
import edu.arizona.clms.model.UserAccount;
import edu.arizona.clms.repository.LabInfoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Reads and updates the single lab information record (SRS 6.1.1) and logs each change. */
@Service
public class LabInfoService {

    private final LabInfoRepository repo;
    private final ActivityLogService log;

    public LabInfoService(LabInfoRepository repo, ActivityLogService log) {
        this.repo = repo;
        this.log = log;
    }

    public LabInfo get() {
        return repo.findFirstByOrderByIdAsc().orElseGet(LabInfo::new);
    }

    @Transactional
    public LabInfo update(LabInfo form, UserAccount by) {
        LabInfo current = get();
        form.setId(current.getId());
        LabInfo saved = repo.save(form);
        log.log(by, "LAB_INFO_UPDATED", "Lab information updated");
        return saved;
    }
}
