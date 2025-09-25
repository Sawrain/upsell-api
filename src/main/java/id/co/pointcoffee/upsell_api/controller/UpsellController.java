package id.co.pointcoffee.upsell_api.controller;


import id.co.pointcoffee.upsell_api.dto.UpsellRequest;
import id.co.pointcoffee.upsell_api.dto.SuggestionDTO;
import id.co.pointcoffee.upsell_api.service.UpsellService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/upsell")
public class UpsellController {

    private final UpsellService upsellService;

    @PostMapping("/suggestions")
    public ResponseEntity<List<SuggestionDTO>> suggestions(@Valid @RequestBody UpsellRequest request) {
        return ResponseEntity.ok(upsellService.suggest(request));
    }
}

