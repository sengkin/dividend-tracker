package demo.dividend;

import demo.dividend.HoldingApi.HoldingView;
import demo.dividend.HoldingApi.NewDividend;
import demo.dividend.HoldingApi.NewHolding;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** HTTP only: read the request, call the service, choose the status code. No business rules here. */
@RestController
@RequestMapping("/api/holdings")
public class HoldingController {
    private final HoldingService service;

    public HoldingController(HoldingService service) {
        this.service = service;
    }

    @GetMapping
    public List<HoldingView> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public HoldingView get(@PathVariable long id) {
        return service.get(id);
    }

    @PostMapping
    public ResponseEntity<HoldingView> create(@Valid @RequestBody NewHolding request) {
        HoldingView created = service.create(request);
        return ResponseEntity.created(URI.create("/api/holdings/" + created.id())).body(created);
    }

    @PostMapping("/{id}/dividends")
    public HoldingView addDividend(@PathVariable long id, @Valid @RequestBody NewDividend request) {
        return service.addDividend(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
