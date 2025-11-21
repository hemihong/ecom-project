package org.ecom.productcatalog.auth;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.ecom.productcatalog.auth.entities.Role;
import org.ecom.productcatalog.auth.repository.RoleRepository;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RoleInitializer {

    private final RoleRepository roleRepository;

    @PostConstruct
    public void initRoles() {
        if (!roleRepository.existsByName("ROLE_ADMIN")) {
            Role admin = new Role();
            admin.setName("ROLE_ADMIN");
            roleRepository.save(admin);
        }

        if (!roleRepository.existsByName("ROLE_CUSTOMER")) {
            Role customer = new Role();
            customer.setName("ROLE_CUSTOMER");
            roleRepository.save(customer);
        }

        System.out.println("✔ Default roles inserted.");
    }
}
