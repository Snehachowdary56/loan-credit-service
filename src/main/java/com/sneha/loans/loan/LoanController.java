package com.sneha.loans.loan;

import com.sneha.loans.loan.LoanDtos.LoanApplicationRequest;
import com.sneha.loans.loan.LoanDtos.LoanDecisionResponse;
import com.sneha.loans.loan.LoanService.Decided;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/loan-applications")
@Tag(name = "Loan applications", description = "Submit loan applications and get an automated credit decision")
public class LoanController {

    private final LoanService service;

    public LoanController(LoanService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Submit a loan application and receive an automated decision")
    public ResponseEntity<LoanDecisionResponse> apply(@Valid @RequestBody LoanApplicationRequest request,
                                                      UriComponentsBuilder uriBuilder) {
        Decided decided = service.apply(request);
        URI location = uriBuilder.path("/api/v1/loan-applications/{id}")
                .buildAndExpand(decided.application().getId()).toUri();
        return ResponseEntity.created(location)
                .body(LoanDecisionResponse.from(decided.application(), decided.reasons()));
    }

    @GetMapping
    @Operation(summary = "List all loan applications")
    public List<LoanDecisionResponse> list() {
        return service.findAll().stream()
                .map(a -> LoanDecisionResponse.from(a, List.of(a.getDecisionReasons() == null ? "" : a.getDecisionReasons())))
                .toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a loan application and its decision by id")
    public LoanDecisionResponse getById(@PathVariable Long id) {
        Decided decided = service.getById(id);
        return LoanDecisionResponse.from(decided.application(), decided.reasons());
    }
}
