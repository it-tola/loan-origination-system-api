package com.it_tola.loan_origination_system.controllers;

import com.it_tola.loan_origination_system.common.enums.ProductStatus;
import com.it_tola.loan_origination_system.customeResponse.MultipleResponse;
import com.it_tola.loan_origination_system.customeResponse.SimpleResponse;
import com.it_tola.loan_origination_system.dto.LoanProductDto;
import com.it_tola.loan_origination_system.services.LoanProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/loan-products")
@RequiredArgsConstructor
class LoanProductController{
    private final LoanProductService loanProductService;

    @PostMapping
    public ResponseEntity<SimpleResponse<LoanProductDto>> create(@Valid @RequestBody LoanProductDto loanProductDto){
        LoanProductDto create = loanProductService.create(loanProductDto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(create.getId())
                .toUri();

        return ResponseEntity
                .created(location)
                .body(SimpleResponse.success("create successfuly",create));
    }

    @GetMapping("/{id}")
    public LoanProductDto getById(@PathVariable UUID id) {
        return loanProductService.getById(id);
    }

    @GetMapping("/code/{code}")
    public LoanProductDto getByCode(@PathVariable String code) {
        return loanProductService.getByCode(code);
    }

    @GetMapping
    public MultipleResponse<LoanProductDto> search(
            @RequestParam(required = false) ProductStatus status,
            @RequestParam(required = false) String keyword,
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        Page<LoanProductDto> products = loanProductService.search(status, keyword, pageable);
        return MultipleResponse.success("Loan products retrieved successfully", products);
    }

    @PutMapping("/{id}")
    public LoanProductDto update(@PathVariable UUID id, @Valid @RequestBody LoanProductDto dto) {
        return loanProductService.update(id, dto);
    }

    @PatchMapping("/{id}/status")
    public LoanProductDto changeStatus(@PathVariable UUID id, @RequestParam ProductStatus status) {
        return loanProductService.changeStatus(id, status);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        loanProductService.delete(id);
        return ResponseEntity.noContent().build();
    }
}