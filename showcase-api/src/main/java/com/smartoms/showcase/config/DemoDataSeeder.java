package com.smartoms.showcase.config;

import com.smartoms.showcase.product.entity.ProductSpecification;
import com.smartoms.showcase.product.entity.ShowcaseProduct;
import com.smartoms.showcase.product.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DemoDataSeeder {

    @Bean
    ApplicationRunner seedShowcaseProducts(ProductRepository products) {
        return args -> {
            if (products.count() > 0) return;
            products.saveAll(List.of(
                    product("Studio Wireless Headphones", "Soft-touch comfort, clear calls, and a warm balanced sound for the long way home.", 4299, 24, "Audio", "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=900&q=85", "#d8d4c8", 4.8, 126, "BESTSELLER", true, specs("Playtime", "Up to 32 hours", "Connection", "Bluetooth 5.3", "Weight", "245 g")),
                    product("Everyday Carry Camera", "A pocket-friendly mirrorless camera made for weekend wandering and everyday moments.", 18990, 9, "Photography", "https://images.unsplash.com/photo-1516035069371-29a1b244cc32?auto=format&fit=crop&w=900&q=85", "#d7d4cf", 4.7, 82, "STAFF PICK", true, specs("Sensor", "24.2 MP APS-C", "Video", "4K UHD", "Includes", "16–50 mm lens")),
                    product("Cloud Knit Headphones", "Lightweight over-ear headphones with a calm fit and an easy all-day listening profile.", 3490, 32, "Audio", "https://images.unsplash.com/photo-1546435770-a3e426bf472b?auto=format&fit=crop&w=900&q=85", "#dce4df", 4.6, 94, null, false, specs("Playtime", "Up to 28 hours", "Connection", "Bluetooth 5.2", "Fit", "Over-ear")),
                    product("Everyday Smartwatch", "Keep your day in view with thoughtful health tracking, useful reminders, and a clean display.", 5990, 18, "Wearables", "https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=900&q=85", "#e4ded1", 4.5, 73, "NEW", true, specs("Display", "1.8 inch AMOLED", "Battery", "Up to 7 days", "Water rating", "5 ATM")),
                    product("Pocket Bluetooth Speaker", "A compact speaker that brings room-filling sound to slow mornings and outdoor afternoons.", 2790, 27, "Audio", "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?auto=format&fit=crop&w=900&q=85", "#dbd6c8", 4.7, 112, null, false, specs("Playtime", "Up to 18 hours", "Connection", "Bluetooth 5.3", "Water rating", "IPX7")),
                    product("Soft Form Desk Light", "A warm, adjustable desk light that makes focused work feel a little more inviting.", 3190, 14, "Workspace", "https://images.unsplash.com/photo-1507473885765-e6ed057f782c?auto=format&fit=crop&w=900&q=85", "#eadfcf", 4.4, 48, null, false, specs("Brightness", "3 dimming levels", "Power", "USB-C", "Material", "Powder-coated steel")),
                    product("Balance Running Shoes", "A cushioned everyday trainer with a breathable upper and a dependable all-day stride.", 4590, 21, "Active life", "https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=900&q=85", "#ead8d1", 4.6, 67, "GOOD MOVE", false, specs("Upper", "Breathable knit", "Midsole", "Lightweight foam", "Fit", "True to size")),
                    product("Arc Compact Keyboard", "A satisfyingly tactile wireless keyboard with a clean footprint for calmer desks.", 3890, 16, "Workspace", "https://images.unsplash.com/photo-1587829741301-dc798b83add3?auto=format&fit=crop&w=900&q=85", "#dedbd2", 4.8, 59, null, true, specs("Layout", "Compact 75%", "Connection", "Bluetooth + USB-C", "Battery", "Up to 3 months"))
            ));
        };
    }

    private ShowcaseProduct product(String name, String description, int price, int quantity, String category,
                                    String image, String color, double rating, int reviews, String badge,
                                    boolean featured, List<ProductSpecification> specifications) {
        return new ShowcaseProduct(name, description, BigDecimal.valueOf(price), quantity, category, image,
                color, BigDecimal.valueOf(rating), reviews, badge, featured, specifications);
    }

    private List<ProductSpecification> specs(String... values) {
        java.util.ArrayList<ProductSpecification> specifications = new java.util.ArrayList<>();
        for (int index = 0; index < values.length; index += 2) {
            specifications.add(new ProductSpecification(values[index], values[index + 1]));
        }
        return specifications;
    }
}
