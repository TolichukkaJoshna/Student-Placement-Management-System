package com.placement.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.placement.domain.Company;
import com.placement.dto.CompanyRequest;
import com.placement.dto.CompanyResponse;
import com.placement.exception.DuplicateResourceException;
import com.placement.exception.ResourceNotFoundException;
import com.placement.repository.CompanyRepository;

@Service
@Transactional
public class CompanyService {

    private final CompanyRepository companyRepository;

    public CompanyService(CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    @Transactional(readOnly = true)
    public List<CompanyResponse> search(String q) {
        return companyRepository.search(blankToNull(q)).stream()
                .map(CompanyResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CompanyResponse getById(Long id) {
        return CompanyResponse.from(find(id));
    }

    public CompanyResponse create(CompanyRequest request) {
        if (companyRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateResourceException("A company with this name already exists");
        }
        Company company = new Company();
        apply(company, request);
        return CompanyResponse.from(companyRepository.save(company));
    }

    public CompanyResponse update(Long id, CompanyRequest request) {
        Company company = find(id);
        if (companyRepository.existsByNameIgnoreCaseAndIdNot(request.getName(), id)) {
            throw new DuplicateResourceException("A company with this name already exists");
        }
        apply(company, request);
        return CompanyResponse.from(companyRepository.save(company));
    }

    public void delete(Long id) {
        Company company = find(id);
        companyRepository.delete(company);
    }

    public Company find(Long id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found: " + id));
    }

    private void apply(Company company, CompanyRequest request) {
        company.setName(request.getName().trim());
        company.setIndustry(request.getIndustry().trim());
        company.setLocation(request.getLocation().trim());
        company.setWebsite(request.getWebsite() == null ? null : request.getWebsite().trim());
        company.setContactEmail(request.getContactEmail().trim());
        company.setDescription(request.getDescription() == null ? null : request.getDescription().trim());
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
