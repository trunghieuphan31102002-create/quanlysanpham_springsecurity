package com.example.validationdemo.config;

import com.example.validationdemo.model.Account;
import com.example.validationdemo.model.Category;
import com.example.validationdemo.model.Role;
import com.example.validationdemo.repository.AccountRepository;
import com.example.validationdemo.repository.CategoryRepository;
import com.example.validationdemo.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (categoryRepository.count() == 0) {
            categoryRepository.save(createCategory("Điện thoại"));
            categoryRepository.save(createCategory("Laptop"));
            categoryRepository.save(createCategory("Máy tính bảng"));
            categoryRepository.save(createCategory("Phụ kiện"));
        }

        if (roleRepository.count() == 0) {
            Role adminRole = new Role();
            adminRole.setName("ROLE_ADMIN");
            roleRepository.save(adminRole);

            Role userRole = new Role();
            userRole.setName("ROLE_USER");
            roleRepository.save(userRole);
        }

        if (accountRepository.count() == 0) {
            Role adminRole = roleRepository.findByName("ROLE_ADMIN").orElseThrow();
            Role userRole = roleRepository.findByName("ROLE_USER").orElseThrow();

            Account admin = new Account();
            admin.setLoginName("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.getRoles().add(adminRole);
            accountRepository.save(admin);

            Account user = new Account();
            user.setLoginName("user1");
            user.setPassword(passwordEncoder.encode("user123"));
            user.getRoles().add(userRole);
            accountRepository.save(user);
        }
    }

    private Category createCategory(String name) {
        Category c = new Category();
        c.setName(name);
        return c;
    }
}
