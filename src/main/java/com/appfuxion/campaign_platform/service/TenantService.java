package com.appfuxion.campaign_platform.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.appfuxion.campaign_platform.repository.TenantRepository;
import com.appfuxion.campaign_platform.entity.Tenant;

@Service
public class TenantService {
	
	@Autowired
	private TenantRepository tenantRepository;
	
	public List<Tenant> findAll(){
		return tenantRepository.findAll();
	}
	
	public Optional<Tenant> findById(Long id) {
        return tenantRepository.findById(id);
    }
	
	//UUID works only for this assessment
	public Tenant createTenant(Tenant tenant) {
		tenant.setApiKey(UUID.randomUUID().toString());
		return tenantRepository.save(tenant);
	}
	
	
}
