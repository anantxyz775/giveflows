package com.giveflow.controller;

import com.giveflow.dto.response.ApiResponse;
import com.giveflow.dto.response.NgoResponse;
import com.giveflow.service.NgoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Public NGO catalog. No authentication required to browse — matches the
 * frontend's directory/home pages, which list and search NGOs before login.
 */
@RestController
@RequestMapping("/api/ngos")
@RequiredArgsConstructor
public class NgoController {

    private final NgoService ngoService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<NgoResponse>>> search(
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(ApiResponse.ok(ngoService.search(search)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<NgoResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(ngoService.getById(id)));
    }
}
