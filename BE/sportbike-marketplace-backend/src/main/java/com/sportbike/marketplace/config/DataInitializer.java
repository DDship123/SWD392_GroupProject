package com.sportbike.marketplace.config;

import com.sportbike.marketplace.entity.AdminProfile;
import com.sportbike.marketplace.entity.Brand;
import com.sportbike.marketplace.entity.BuyerProfile;
import com.sportbike.marketplace.entity.Category;
import com.sportbike.marketplace.entity.InspectorProfile;
import com.sportbike.marketplace.entity.SellerProfile;
import com.sportbike.marketplace.entity.ServiceFee;
import com.sportbike.marketplace.entity.User;
import com.sportbike.marketplace.entity.Wishlist;
import com.sportbike.marketplace.enums.UserRole;
import com.sportbike.marketplace.enums.UserStatus;
import com.sportbike.marketplace.repository.AdminProfileRepository;
import com.sportbike.marketplace.repository.BrandRepository;
import com.sportbike.marketplace.repository.BuyerProfileRepository;
import com.sportbike.marketplace.repository.CategoryRepository;
import com.sportbike.marketplace.repository.InspectorProfileRepository;
import com.sportbike.marketplace.repository.SellerProfileRepository;
import com.sportbike.marketplace.repository.ServiceFeeRepository;
import com.sportbike.marketplace.repository.UserRepository;
import com.sportbike.marketplace.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@Profile("dev")
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {
    private final UserRepository userRepository;
    private final AdminProfileRepository adminProfileRepository;
    private final InspectorProfileRepository inspectorProfileRepository;
    private final SellerProfileRepository sellerProfileRepository;
    private final BuyerProfileRepository buyerProfileRepository;
    private final WishlistRepository wishlistRepository;
    private final BrandRepository brandRepository;
    private final CategoryRepository categoryRepository;
    private final ServiceFeeRepository serviceFeeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        seedLookups();
        seedUsers();
    }

    private void seedLookups() {
        seedBrand("Trek", "USA");
        seedBrand("Giant", "Taiwan");
        seedBrand("Specialized", "USA");
        seedBrand("Cannondale", "USA");
        seedCategory("Road Bike", "Xe đạp đua đường trường");
        seedCategory("Mountain Bike", "Xe đạp địa hình");
        seedCategory("Gravel Bike", "Xe đạp gravel đa địa hình");
        seedCategory("Triathlon Bike", "Xe đạp thi đấu ba môn phối hợp");
        if (serviceFeeRepository.count() == 0) {
            ServiceFee fee = new ServiceFee();
            fee.setName("Phí nền tảng tiêu chuẩn");
            fee.setPercentage(2.0);
            fee.setFixedAmount(BigDecimal.ZERO);
            fee.setEffectiveFrom(LocalDate.now());
            serviceFeeRepository.save(fee);
        }
    }

    private void seedUsers() {
        if (userRepository.findByEmailIgnoreCase("admin@sportbike.local").isEmpty()) {
            User admin = createUser("System Admin", "admin@sportbike.local", "Admin@123", UserRole.ADMIN);
            AdminProfile profile = new AdminProfile();
            profile.setUser(admin);
            profile.setEmployeeCode("ADM-001");
            adminProfileRepository.save(profile);
        }
        if (userRepository.findByEmailIgnoreCase("inspector@sportbike.local").isEmpty()) {
            User inspector = createUser("Demo Inspector", "inspector@sportbike.local", "Inspector@123", UserRole.INSPECTOR);
            InspectorProfile profile = new InspectorProfile();
            profile.setUser(inspector);
            profile.setCertificateNumber("INSP-CERT-001");
            profile.setSpecialization("Road bike & Mountain bike");
            profile.setVerified(true);
            inspectorProfileRepository.save(profile);
        }
        if (userRepository.findByEmailIgnoreCase("seller@sportbike.local").isEmpty()) {
            User seller = createUser("Demo Seller", "seller@sportbike.local", "Seller@123", UserRole.SELLER);
            SellerProfile profile = new SellerProfile();
            profile.setUser(seller);
            profile.setShopName("SportBike Demo Shop");
            profile.setVerified(true);
            sellerProfileRepository.save(profile);
        }
        if (userRepository.findByEmailIgnoreCase("buyer@sportbike.local").isEmpty()) {
            User buyer = createUser("Demo Buyer", "buyer@sportbike.local", "Buyer@123", UserRole.BUYER);
            BuyerProfile profile = new BuyerProfile();
            profile.setUser(buyer);
            buyerProfileRepository.save(profile);
            Wishlist wishlist = new Wishlist();
            wishlist.setBuyer(buyer);
            wishlistRepository.save(wishlist);
        }
    }

    private User createUser(String fullName, String email, String password, UserRole role) {
        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(role);
        user.setStatus(UserStatus.ACTIVE);
        return userRepository.save(user);
    }

    private void seedBrand(String name, String country) {
        if (!brandRepository.existsByNameIgnoreCase(name)) {
            Brand brand = new Brand();
            brand.setName(name);
            brand.setCountry(country);
            brandRepository.save(brand);
        }
    }

    private void seedCategory(String name, String description) {
        if (!categoryRepository.existsByNameIgnoreCase(name)) {
            Category category = new Category();
            category.setName(name);
            category.setDescription(description);
            categoryRepository.save(category);
        }
    }
}
