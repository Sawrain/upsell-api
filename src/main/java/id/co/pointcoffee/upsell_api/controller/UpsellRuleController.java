package id.co.pointcoffee.upsell_api.controller;


import id.co.pointcoffee.upsell_api.dto.*;
import id.co.pointcoffee.upsell_api.entity.UpsellRule.TimeBucket;
import id.co.pointcoffee.upsell_api.service.UpsellRuleAdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/upsell/rules")
public class UpsellRuleController {

    private final UpsellRuleAdminService service;

    @GetMapping
    public ResponseEntity<Page<UpsellRuleDTO>> list(
            @RequestParam(required=false) String antecedentSku,
            @RequestParam(required=false) String consequentSku,
            @RequestParam(required=false) TimeBucket timeBucket,
            @RequestParam(required=false) Double minConfidence,
            Pageable pageable
    ) {
        return ResponseEntity.ok(service.list(antecedentSku, consequentSku, timeBucket, minConfidence, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UpsellRuleDTO> get(@PathVariable UUID id) {
        return ResponseEntity.ok(service.get(id));
    }

    @PostMapping
    public ResponseEntity<UpsellRuleDTO> create(@Valid @RequestBody UpsellRuleCreateRequest req) {
        return ResponseEntity.ok(service.create(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UpsellRuleDTO> update(@PathVariable UUID id, @Valid @RequestBody UpsellRuleUpdateRequest req) {
        return ResponseEntity.ok(service.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
