package com.gym.gymmanagementsys.config;

import com.gym.gymmanagementsys.branch.Branch;
import com.gym.gymmanagementsys.branch.BranchRepository;
import com.gym.gymmanagementsys.branch.Location;
import com.gym.gymmanagementsys.branch.LocationRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {
    private final LocationRepository locationRepo;
    private final BranchRepository branchRepo;

    public DataSeeder(LocationRepository locationRepo, BranchRepository branchRepo) {
        this.locationRepo = locationRepo;
        this.branchRepo = branchRepo;
    }

    @Override
    public void run(String... args) {
        if (branchRepo.count() == 0) {
            createBranch("Butuan Branch", "Butuan City", "8600");
            createBranch("Cagayan De Oro Branch", "Cagayan de Oro City", "9000");
        }
    }

    private void createBranch(String branchName, String city, String postalCode) {
        Location loc = new Location();
        loc.setStreetAddress("Main Street"); // change to the real street if you want
        loc.setPostalCode(postalCode);
        loc.setCity(city);
        locationRepo.save(loc);

        Branch b = new Branch();
        b.setBranchName(branchName);
        b.setLocation(loc);
        branchRepo.save(b);
    }
}