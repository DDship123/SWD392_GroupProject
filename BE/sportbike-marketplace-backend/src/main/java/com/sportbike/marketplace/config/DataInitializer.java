package com.sportbike.marketplace.config;

import com.sportbike.marketplace.entity.AdminProfile;
import com.sportbike.marketplace.entity.Bicycle;
import com.sportbike.marketplace.entity.BicycleListing;
import com.sportbike.marketplace.entity.Brand;
import com.sportbike.marketplace.entity.BuyerProfile;
import com.sportbike.marketplace.entity.Category;
import com.sportbike.marketplace.entity.InspectorProfile;
import com.sportbike.marketplace.entity.ListingMedia;
import com.sportbike.marketplace.entity.SellerProfile;
import com.sportbike.marketplace.entity.ServiceFee;
import com.sportbike.marketplace.entity.User;
import com.sportbike.marketplace.entity.Wishlist;
import com.sportbike.marketplace.enums.BicycleCondition;
import com.sportbike.marketplace.enums.ListingStatus;
import com.sportbike.marketplace.enums.MediaType;
import com.sportbike.marketplace.enums.UserRole;
import com.sportbike.marketplace.enums.UserStatus;
import com.sportbike.marketplace.repository.AdminProfileRepository;
import com.sportbike.marketplace.repository.BicycleListingRepository;
import com.sportbike.marketplace.repository.BicycleRepository;
import com.sportbike.marketplace.repository.BrandRepository;
import com.sportbike.marketplace.repository.BuyerProfileRepository;
import com.sportbike.marketplace.repository.CategoryRepository;
import com.sportbike.marketplace.repository.InspectorProfileRepository;
import com.sportbike.marketplace.repository.ListingMediaRepository;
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
import java.time.LocalDateTime;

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
    private final BicycleRepository bicycleRepository;
    private final BicycleListingRepository bicycleListingRepository;
    private final ListingMediaRepository listingMediaRepository;
    private final BrandRepository brandRepository;
    private final CategoryRepository categoryRepository;
    private final ServiceFeeRepository serviceFeeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        seedLookups();
        seedUsers();
        seedListings();
    }

    private void seedLookups() {
        seedBrand("Trek", "USA");
        seedBrand("Giant", "Taiwan");
        seedBrand("Specialized", "USA");
        seedBrand("Cannondale", "USA");
        seedBrand("Cervelo", "Canada");
        seedBrand("Bianchi", "Italy");
        seedBrand("Merida", "Taiwan");
        seedBrand("Scott", "Switzerland");
        seedBrand("Pinarello", "Italy");
        seedBrand("BMC", "Switzerland");
        seedBrand("Polygon", "Indonesia");
        seedBrand("Look", "France");
        seedCategory("Road Bike", "Xe đạp đua đường trường");
        seedCategory("Mountain Bike", "Xe đạp địa hình");
        seedCategory("Gravel Bike", "Xe đạp gravel đa địa hình");
        seedCategory("Triathlon Bike", "Xe đạp thi đấu ba môn phối hợp");
        seedCategory("Aero Road Bike", "Xe đạp đường trường khí động học");
        seedCategory("Endurance Bike", "Xe đường trường dành cho quãng đường dài");
        seedCategory("Cyclocross Bike", "Xe cyclocross cho địa hình hỗn hợp");
        seedCategory("Time Trial Bike", "Xe tính giờ tốc độ cao");
        seedCategory("Hybrid Fitness Bike", "Xe thể thao lai dùng tập luyện hằng ngày");
        seedCategory("Folding Sport Bike", "Xe thể thao gấp gọn");
        if (serviceFeeRepository.count() == 0) {
            ServiceFee fee = new ServiceFee();
            fee.setName("Phí nền tảng tiêu chuẩn");
            fee.setPercentage(2.0);
            fee.setFixedAmount(BigDecimal.ZERO);
            fee.setEffectiveFrom(LocalDate.now());
            serviceFeeRepository.save(fee);
        }
        seedServiceFee("Phí hỗ trợ kiểm định", 1.5, BigDecimal.valueOf(50000), LocalDate.now().minusMonths(6));
        seedServiceFee("Phí giao dịch cao cấp", 2.5, BigDecimal.valueOf(100000), LocalDate.now().minusMonths(3));
        seedServiceFee("Phí người bán mới", 1.0, BigDecimal.ZERO, LocalDate.now().minusMonths(1));
        seedServiceFee("Phí niêm yết nổi bật", 0.0, BigDecimal.valueOf(150000), LocalDate.now().minusWeeks(2));
        seedServiceFee("Phí bảo vệ thanh toán", 1.2, BigDecimal.valueOf(30000), LocalDate.now());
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
        seedSeller("Nguyen Minh Shop", "seller.minh@sportbike.local", "0901000001", "Minh Cycling Garage", 4.8, 42, true);
        seedSeller("Le Anh Bikes", "seller.anh@sportbike.local", "0901000002", "Anh Performance Bikes", 4.6, 31, true);
        seedSeller("Tran Bao Cycle", "seller.bao@sportbike.local", "0901000003", "Bao Road Lab", 4.3, 18, true);
        seedSeller("Pham Huy Sport", "seller.huy@sportbike.local", "0901000004", "Huy Sportbike Corner", 4.1, 12, false);
        seedSeller("Vo Long Wheels", "seller.long@sportbike.local", "0901000005", "Long Carbon Wheels", 4.9, 55, true);
        seedSeller("Dang Khoa Bike", "seller.khoa@sportbike.local", "0901000006", "Khoa Bike Studio", 4.4, 24, true);

        seedBuyer("Hoang Gia Huy", "buyer.huy@sportbike.local", "0912000001", 4.7);
        seedBuyer("Mai Thanh Truc", "buyer.truc@sportbike.local", "0912000002", 4.5);
        seedBuyer("Do Quang Vinh", "buyer.vinh@sportbike.local", "0912000003", 4.2);
        seedBuyer("Bui Ngoc Han", "buyer.han@sportbike.local", "0912000004", 4.9);
        seedBuyer("Pham Tuan Kiet", "buyer.kiet@sportbike.local", "0912000005", 4.1);
        seedBuyer("Nguyen Lan Chi", "buyer.chi@sportbike.local", "0912000006", 4.6);

        seedInspector("Pham Thanh Inspector", "inspector.thanh@sportbike.local", "0923000001",
                "INSP-CERT-002", "Carbon frame & drivetrain", 4.7, true);
        seedInspector("Do Minh Inspector", "inspector.minh@sportbike.local", "0923000002",
                "INSP-CERT-003", "Mountain bike suspension", 4.5, true);
        seedInspector("Le Gia Inspector", "inspector.gia@sportbike.local", "0923000003",
                "INSP-CERT-004", "Triathlon bike fitting", 4.3, true);
        seedInspector("Tran Nhat Inspector", "inspector.nhat@sportbike.local", "0923000004",
                "INSP-CERT-005", "Used bike safety checks", 4.6, true);
        seedInspector("Vo Khanh Inspector", "inspector.khanh@sportbike.local", "0923000005",
                "INSP-CERT-006", "Wheelset & brake systems", 4.4, false);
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

    private void seedSeller(String fullName, String email, String phoneNumber, String shopName,
                            double rating, int transactions, boolean verified) {
        if (userRepository.findByEmailIgnoreCase(email).isPresent()) {
            return;
        }
        User seller = createUser(fullName, email, "Seller@123", UserRole.SELLER);
        seller.setPhoneNumber(phoneNumber);
        seller = userRepository.save(seller);

        SellerProfile profile = new SellerProfile();
        profile.setUser(seller);
        profile.setShopName(shopName);
        profile.setSellerRating(rating);
        profile.setTotalTransactions(transactions);
        profile.setVerified(verified);
        sellerProfileRepository.save(profile);
    }

    private void seedBuyer(String fullName, String email, String phoneNumber, double reputationScore) {
        if (userRepository.findByEmailIgnoreCase(email).isPresent()) {
            return;
        }
        User buyer = createUser(fullName, email, "Buyer@123", UserRole.BUYER);
        buyer.setPhoneNumber(phoneNumber);
        buyer = userRepository.save(buyer);

        BuyerProfile profile = new BuyerProfile();
        profile.setUser(buyer);
        profile.setReputationScore(reputationScore);
        buyerProfileRepository.save(profile);

        Wishlist wishlist = new Wishlist();
        wishlist.setBuyer(buyer);
        wishlistRepository.save(wishlist);
    }

    private void seedInspector(String fullName, String email, String phoneNumber, String certificateNumber,
                               String specialization, double averageRating, boolean verified) {
        if (userRepository.findByEmailIgnoreCase(email).isPresent()) {
            return;
        }
        User inspector = createUser(fullName, email, "Inspector@123", UserRole.INSPECTOR);
        inspector.setPhoneNumber(phoneNumber);
        inspector = userRepository.save(inspector);

        InspectorProfile profile = new InspectorProfile();
        profile.setUser(inspector);
        profile.setCertificateNumber(certificateNumber);
        profile.setSpecialization(specialization);
        profile.setAverageRating(averageRating);
        profile.setVerified(verified);
        inspectorProfileRepository.save(profile);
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

    private void seedServiceFee(String name, double percentage, BigDecimal fixedAmount, LocalDate effectiveFrom) {
        boolean exists = serviceFeeRepository.findAll().stream()
                .anyMatch(fee -> fee.getName().equalsIgnoreCase(name));
        if (!exists) {
            ServiceFee fee = new ServiceFee();
            fee.setName(name);
            fee.setPercentage(percentage);
            fee.setFixedAmount(fixedAmount);
            fee.setEffectiveFrom(effectiveFrom);
            serviceFeeRepository.save(fee);
        }
    }

    private void seedListings() {
        seedListing("Trek Emonda SL 6 Disc 2022 - size 52",
                "Xe road carbon nhẹ, groupset Shimano 105 Di2, phù hợp leo đèo và đi tour cuối tuần.",
                "seller.minh@sportbike.local", "Trek", "Road Bike", "Emonda SL 6 Disc", 2022,
                "52", "Carbon", "700C", "Gloss Crimson", "Shimano 105 Di2", "Hydraulic disc",
                3600.0, BicycleCondition.LIKE_NEW, "Đi khoảng 3.600 km, bảo dưỡng định kỳ.",
                "Thay dây quấn ghi đông và má phanh trước.", BigDecimal.valueOf(58000000),
                true, "Quận 7, TP. Hồ Chí Minh", 128);
        seedListing("Giant TCR Advanced Pro 1 2021",
                "Khung carbon TCR Advanced Pro, bánh carbon SLR, xe đã căn chỉnh sẵn để chạy gran fondo.",
                "seller.anh@sportbike.local", "Giant", "Aero Road Bike", "TCR Advanced Pro 1", 2021,
                "M", "Carbon", "700C", "Metallic Blue", "Shimano Ultegra R8000", "Hydraulic disc",
                5200.0, BicycleCondition.GOOD, "Dùng tập luyện 2 năm, không té ngã nặng.",
                "Đã thay cassette và xích mới tháng trước.", BigDecimal.valueOf(46500000),
                true, "Cầu Giấy, Hà Nội", 94);
        seedListing("Specialized Roubaix Sport endurance 2020",
                "Xe endurance êm, có Future Shock, hợp đi đường dài và mặt đường xấu.",
                "seller.bao@sportbike.local", "Specialized", "Endurance Bike", "Roubaix Sport", 2020,
                "54", "Carbon", "700C", "Satin Black", "Shimano 105 R7000", "Hydraulic disc",
                7800.0, BicycleCondition.GOOD, "Chạy brevet và cafe ride, luôn để trong nhà.",
                "Bảo dưỡng full bike sau Tết.", BigDecimal.valueOf(39800000),
                true, "Hải Châu, Đà Nẵng", 76);
        seedListing("Cannondale Scalpel HT Carbon 3 2022",
                "Hardtail carbon nhẹ cho XC, phuộc RockShox SID, lốp còn dày.",
                "seller.huy@sportbike.local", "Cannondale", "Mountain Bike", "Scalpel HT Carbon 3", 2022,
                "M", "Carbon", "29 inch", "Rally Red", "Shimano Deore XT", "Hydraulic disc",
                2400.0, BicycleCondition.LIKE_NEW, "Chạy trail nhẹ cuối tuần, chưa thi đấu.",
                "Không có sửa chữa lớn.", BigDecimal.valueOf(52000000),
                false, "Thủ Đức, TP. Hồ Chí Minh", 61);
        seedListing("Cervelo P-Series triathlon ready 2021",
                "Xe triathlon đã lắp aerobars, phù hợp tập Ironman và time trial.",
                "seller.long@sportbike.local", "Cervelo", "Triathlon Bike", "P-Series", 2021,
                "51", "Carbon", "700C", "White/Black", "Shimano Ultegra", "Hydraulic disc",
                4100.0, BicycleCondition.GOOD, "Dùng tập triathlon, ít đi phố.",
                "Thay chain, căn chỉnh phanh và đề.", BigDecimal.valueOf(69000000),
                true, "Nha Trang, Khánh Hòa", 143);
        seedListing("Bianchi Impulso Allroad gravel 2023",
                "Gravel nhôm nhẹ, màu celeste đặc trưng, sẵn baga và vỏ 40mm.",
                "seller.khoa@sportbike.local", "Bianchi", "Gravel Bike", "Impulso Allroad", 2023,
                "55", "Aluminum", "700C", "Celeste", "Shimano GRX 600", "Hydraulic disc",
                1800.0, BicycleCondition.LIKE_NEW, "Dùng đi làm và gravel nhẹ.",
                "Chưa sửa chữa, chỉ bảo dưỡng vệ sinh.", BigDecimal.valueOf(33500000),
                true, "Biên Hòa, Đồng Nai", 88);
        seedListing("Scott Addict 20 Disc 2020",
                "Road bike carbon cân bằng giữa tốc độ và độ thoải mái, cấu hình tốt trong tầm giá.",
                "seller.minh@sportbike.local", "Scott", "Road Bike", "Addict 20 Disc", 2020,
                "S", "Carbon", "700C", "Matte Grey", "Shimano 105 R7000", "Hydraulic disc",
                6400.0, BicycleCondition.GOOD, "Xe tập luyện đều, lịch sử rõ ràng.",
                "Thay lốp Continental GP5000.", BigDecimal.valueOf(31500000),
                true, "Bình Thạnh, TP. Hồ Chí Minh", 57);
        seedListing("Pinarello Prince FX Ultegra 2019",
                "Khung carbon aero, dáng Ý nổi bật, phù hợp người muốn nâng cấp từ entry carbon.",
                "seller.anh@sportbike.local", "Pinarello", "Aero Road Bike", "Prince FX", 2019,
                "53", "Carbon", "700C", "Navy Gloss", "Shimano Ultegra R8000", "Rim brake",
                9500.0, BicycleCondition.FAIR, "Đã đi nhiều chuyến đường dài, vẫn vận hành ổn.",
                "Sơn có xước nhẹ, đã thay dây đề.", BigDecimal.valueOf(44500000),
                true, "Tân Bình, TP. Hồ Chí Minh", 112);
    }

    private void seedListing(String title, String description, String sellerEmail, String brandName, String categoryName,
                             String modelName, int manufactureYear, String frameSize, String frameMaterial,
                             String wheelSize, String color, String groupset, String brakeType, double mileage,
                             BicycleCondition condition, String usageHistory, String repairHistory, BigDecimal price,
                             boolean negotiable, String location, long viewCount) {
        if (bicycleListingRepository.existsByTitleIgnoreCase(title)) {
            return;
        }

        User seller = userRepository.findByEmailIgnoreCase(sellerEmail)
                .orElseThrow(() -> new IllegalStateException("Missing demo seller: " + sellerEmail));
        Brand brand = brandRepository.findAll().stream()
                .filter(candidate -> candidate.getName().equalsIgnoreCase(brandName))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing demo brand: " + brandName));
        Category category = categoryRepository.findAll().stream()
                .filter(candidate -> candidate.getName().equalsIgnoreCase(categoryName))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing demo category: " + categoryName));

        Bicycle bicycle = new Bicycle();
        bicycle.setBrand(brand);
        bicycle.setModelName(modelName);
        bicycle.setManufactureYear(manufactureYear);
        bicycle.setFrameSize(frameSize);
        bicycle.setFrameMaterial(frameMaterial);
        bicycle.setWheelSize(wheelSize);
        bicycle.setColor(color);
        bicycle.setGroupset(groupset);
        bicycle.setBrakeType(brakeType);
        bicycle.setMileage(mileage);
        bicycle.setCondition(condition);
        bicycle.setUsageHistory(usageHistory);
        bicycle.setRepairHistory(repairHistory);
        bicycle = bicycleRepository.save(bicycle);

        BicycleListing listing = new BicycleListing();
        listing.setSeller(seller);
        listing.setBicycle(bicycle);
        listing.setCategory(category);
        listing.setTitle(title);
        listing.setDescription(description);
        listing.setPrice(price);
        listing.setNegotiable(negotiable);
        listing.setLocation(location);
        listing.setStatus(ListingStatus.ACTIVE);
        listing.setViewCount(viewCount);
        listing.setPublishedAt(LocalDateTime.now().minusDays(7));
        listing.setExpiredAt(LocalDateTime.now().plusDays(53));
        listing = bicycleListingRepository.save(listing);

        ListingMedia media = new ListingMedia();
        media.setListing(listing);
        media.setMediaUrl("https://images.unsplash.com/photo-1485965120184-e220f721d03e");
        media.setMediaType(MediaType.IMAGE);
        media.setDisplayOrder(1);
        media.setThumbnail(true);
        listingMediaRepository.save(media);
    }
}
