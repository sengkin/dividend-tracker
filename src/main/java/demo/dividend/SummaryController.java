package demo.dividend;

import demo.dividend.SummaryService.SummaryView;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** HTTP only: read the request, call the service, choose the status code. No business rules here. */
@RestController
@RequestMapping("/api/summary")
public class SummaryController {
    private final SummaryService service;

    public SummaryController(SummaryService service) {
        this.service = service;
    }

    @GetMapping
    public SummaryView summary() {
        return service.summarize();
    }
}
