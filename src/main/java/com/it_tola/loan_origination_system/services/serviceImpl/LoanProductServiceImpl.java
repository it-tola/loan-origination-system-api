package com.it_tola.loan_origination_system.services.serviceImpl;

import com.it_tola.loan_origination_system.Exception.BusinessException;
import com.it_tola.loan_origination_system.Exception.ResourceNotFoundhandler;
import com.it_tola.loan_origination_system.common.entity.LoanProduct;
import com.it_tola.loan_origination_system.common.enums.FeeCalcType;
import com.it_tola.loan_origination_system.common.enums.ProductStatus;
import com.it_tola.loan_origination_system.dto.EligibilityDto;
import com.it_tola.loan_origination_system.dto.FeeConfigDto;
import com.it_tola.loan_origination_system.dto.LoanProductDto;
import com.it_tola.loan_origination_system.mappers.LoanProductMapper;
import com.it_tola.loan_origination_system.repository.LoanProductRepository;
import com.it_tola.loan_origination_system.services.LoanProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static com.it_tola.loan_origination_system.common.enums.ProductStatus.*;

@Service
@RequiredArgsConstructor
public class LoanProductServiceImpl implements LoanProductService {
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final Map<ProductStatus, Set<ProductStatus>> TRANSITIONS = Map.of(
            DRAFT,    EnumSet.of(ACTIVE, RETIRED),
            ACTIVE,   EnumSet.of(INACTIVE, RETIRED),
            INACTIVE, EnumSet.of(ACTIVE, RETIRED),
            RETIRED,  EnumSet.noneOf(ProductStatus.class)
    );
    private final LoanProductRepository loanProductRepository;
    private final LoanProductMapper loanProductMapper;
    @Override
    public LoanProductDto create(LoanProductDto loanProductDto) {
        validateRules(loanProductDto);
        if(loanProductRepository.existsByCode(loanProductDto.getCode())){
            throw new BusinessException(HttpStatus.CONFLICT,
                    "Loan product code already exists: " + loanProductDto.getCode());
        }
        LoanProduct entity = loanProductMapper.toEntity(loanProductDto);
        entity.setStatus(DRAFT);
        LoanProduct save = loanProductRepository.save(entity);
        return loanProductMapper.toDto(save);
    }

    @Override
    public LoanProductDto update(UUID id, LoanProductDto loanProductDto) {
        LoanProduct entity = findOrThrow(id);
        if(entity.getStatus() == RETIRED){
            throw new BusinessException(HttpStatus.CONFLICT, "Retired products cannot be modified");
        }
        if(!entity.getCode().equals(loanProductDto.getCode()) && loanProductRepository.existsByCode(loanProductDto.getCode()))
            throw new BusinessException(HttpStatus.CONFLICT,
                    "Loan product code already exists: " + loanProductDto.getCode());

        validateRules(loanProductDto);
        loanProductMapper.updateEntity(loanProductDto,entity);
        LoanProduct save = loanProductRepository.save(entity);
        return loanProductMapper.toDto(save);
    }

    @Override
    public LoanProductDto getById(UUID id) {
        return loanProductMapper.toDto(findOrThrow(id));
    }

    @Override
    public LoanProductDto getByCode(String code) {
        return loanProductRepository.findByCode(code)
                .map(loanProductMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundhandler("Loan Product"+code));
    }

    @Override
    public Page<LoanProductDto> search(ProductStatus productStatus,
            String keyWord, Pageable pageable) {

        boolean hasKeyWord = keyWord != null && !keyWord.isBlank();

        Page<LoanProduct> loanProducts;

        if (productStatus != null && hasKeyWord) {
            loanProducts = loanProductRepository
                    .findByStatusAndNameContainingIgnoreCase(
                            productStatus, keyWord, pageable);

        } else if (productStatus != null) {
            loanProducts = loanProductRepository
                    .findByStatus(productStatus, pageable);

        } else if (hasKeyWord) {
            loanProducts = loanProductRepository
                    .findByNameContainingIgnoreCase(keyWord, pageable);

        } else {
            loanProducts = loanProductRepository.findAll(pageable);
        }

        return loanProducts.map(loanProductMapper::toDto);
    }

    @Override
    public LoanProductDto changeStatus(UUID id, ProductStatus productStatus) {
        LoanProduct entity = findOrThrow(id);
        ProductStatus current = entity.getStatus();
        if(!TRANSITIONS.getOrDefault(current,Set.of()).contains(productStatus)){
            throw new BusinessException(HttpStatus.CONFLICT,
                    "Cannot change status from " + current + " to " + productStatus);
        }
        if(productStatus == ACTIVE && entity.getEffectiveTo()!=null && entity.getEffectiveTo().isBefore(LocalDate.now()))
            throw new BusinessException(HttpStatus.BAD_REQUEST,
                    "Cannot activate a product whose effectiveTo date is in the past");

        entity.setStatus(productStatus);
        LoanProduct save = loanProductRepository.save(entity);
        return loanProductMapper.toDto(save);
    }

    @Override
    public void delete(UUID id) {
        LoanProduct entity = findOrThrow(id);
        if(entity.getStatus()!= DRAFT)
            throw new BusinessException(HttpStatus.CONFLICT,
                    "Only DRAFT products can be deleted. Retire the product instead.");

        loanProductRepository.delete(entity);
    }

    private LoanProduct findOrThrow(UUID id) {
        return loanProductRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundhandler("LoanProduct"+ id));
    }

    /** Cross-field rules that annotations cannot express. Collects all errors into one response. */
    private void validateRules(LoanProductDto r) {
        List<String> errors = new ArrayList<>();

        if (r.getMinAmount().compareTo(r.getMaxAmount()) > 0)
            errors.add("minAmount must be <= maxAmount");

        if (r.getMinAnnualRate().compareTo(r.getMaxAnnualRate()) > 0)
            errors.add("minAnnualRate must be <= maxAnnualRate");

        if (r.getDefaultAnnualRate().compareTo(r.getMinAnnualRate()) < 0
                || r.getDefaultAnnualRate().compareTo(r.getMaxAnnualRate()) > 0)
            errors.add("defaultAnnualRate must be between minAnnualRate and maxAnnualRate");

        if (r.getMinTenorMonths() > r.getMaxTenorMonths())
            errors.add("minTenorMonths must be <= maxTenorMonths");

        if (r.getGracePeriodMonths() != null && r.getGracePeriodMonths() >= r.getMaxTenorMonths())
            errors.add("gracePeriodMonths must be < maxTenorMonths");

        if (r.getEffectiveFrom() != null && r.getEffectiveTo() != null
                && r.getEffectiveTo().isBefore(r.getEffectiveFrom()))
            errors.add("effectiveTo must be >= effectiveFrom");

        if (r.getFees() != null) {
            for (FeeConfigDto fee : r.getFees()) {
                if (fee.getCalcType() == FeeCalcType.PERCENT && fee.getValue().compareTo(HUNDRED) > 0)
                    errors.add("Fee " + fee.getType() + ": percentage cannot exceed 100");
            }
        }

        EligibilityDto el = r.getEligibility();
        if (el != null && el.getMinAge() != null && el.getMaxAge() != null && el.getMinAge() > el.getMaxAge())
            errors.add("eligibility.minAge must be <= eligibility.maxAge");

        if (!errors.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, String.join("; ", errors));
        }
    }

}
