package com.logistics.app.settings.service;

import com.logistics.app.common.storage.FileStorageService;
import com.logistics.app.customer.entity.StateCode;
import com.logistics.app.customer.repository.StateCodeRepository;
import com.logistics.app.settings.dto.CompanySettingsForm;
import com.logistics.app.settings.entity.CompanySettings;
import com.logistics.app.settings.repository.CompanySettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CompanySettingsService {

    private final CompanySettingsRepository companySettingsRepository;
    private final StateCodeRepository stateCodeRepository;
    private final FileStorageService fileStorageService;

    @Transactional(readOnly = true)
    public CompanySettings get() {
        return companySettingsRepository.findSingleton()
                .orElseThrow(() -> new IllegalStateException("Company settings row is missing"));
    }

    public CompanySettings update(CompanySettingsForm form) {
        CompanySettings settings = get();
        settings.setCompanyName(form.getCompanyName());
        settings.setAddress(form.getAddress());
        settings.setGstin(form.getGstin() == null || form.getGstin().isBlank() ? null : form.getGstin().toUpperCase());
        settings.setState(form.getStateCode() == null || form.getStateCode().isBlank()
                ? null
                : stateCodeRepository.findById(form.getStateCode()).orElse(null));
        settings.setBankName(form.getBankName());
        settings.setBankAccountNumber(form.getBankAccountNumber());
        settings.setBankIfsc(form.getBankIfsc());
        settings.setDefaultGstRatePercent(form.getDefaultGstRatePercent());

        if (form.getLogo() != null && !form.getLogo().isEmpty()) {
            String storedPath = fileStorageService.store(form.getLogo(), "settings/logo");
            settings.setLogoPath(storedPath);
        }
        return companySettingsRepository.save(settings);
    }
}
