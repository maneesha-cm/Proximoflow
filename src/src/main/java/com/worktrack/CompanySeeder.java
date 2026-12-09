package com.worktrack;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Creates your companies when the app starts.
 * TO ADD A COMPANY: add its name to the list below, then stop and run the app again.
 */
@Component
public class CompanySeeder implements CommandLineRunner {
    private static final String[] COMPANIES = {
            "Findfingers",
            "YemQpro",
            "MicroConnect",
            "RicheRoot",
            "KeralaRoot",
    };

    private final CompanyRepository companies;

    public CompanySeeder(CompanyRepository companies) {
        this.companies = companies;
    }

    @Override
    public void run(String... args) {
        for (String name : COMPANIES) {
            if (companies.findByNameIgnoreCase(name).isEmpty()) {
                companies.save(new Company(name));
            }
        }
    }
}