package com.newonecafe.demo.service;


import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.newonecafe.demo.model.Menu;
import com.newonecafe.demo.repo.MenuRepository;
import com.newonecafe.demo.subModel.MenuCategory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MenuService {
    private final MenuRepository menuRepository;
    private final Cloudinary cloudinary;

    // Add menu item with image
    public Menu addMenu(Menu menu, MultipartFile image) {
        try {
            if (image != null && !image.isEmpty()) {
                Map uploadResult = cloudinary.uploader().upload(
                        image.getBytes(),
                        ObjectUtils.asMap(
                                "folder", "menu",
                                "resource_type", "image"
                        )
                );
                menu.setImageUrl(uploadResult.get("secure_url").toString());
            }
            return menuRepository.save(menu);
        } catch (Exception e) {
            throw new RuntimeException("Failed to upload menu image: " + e.getMessage());
        }
    }

    // Delete menu item
    public void deleteMenu(String menuId) {
        Menu menu = menuRepository.findById(menuId)
                .orElseThrow(() -> new RuntimeException("Menu item not found"));

        try {
            // Delete image from Cloudinary
            if (menu.getImageUrl() != null && !menu.getImageUrl().isEmpty()) {
                String publicId = extractPublicId(menu.getImageUrl());
                cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete menu image from Cloudinary", e);
        }

        menuRepository.deleteById(menuId);
    }

    // Update availability
    public Menu updateAvailability(String menuId) {
        Menu menu = menuRepository.findById(menuId)
                .orElseThrow(() -> new RuntimeException("Menu item not found"));

        menu.setAvailable(!menu.isAvailable());
        return menuRepository.save(menu);
    }

    // Update menu image
    public Menu updateImage(String menuId, MultipartFile newImage) {
        Menu menu = menuRepository.findById(menuId)
                .orElseThrow(() -> new RuntimeException("Menu item not found"));

        try {
            // Delete old image
            if (menu.getImageUrl() != null && !menu.getImageUrl().isEmpty()) {
                String oldPublicId = extractPublicId(menu.getImageUrl());
                cloudinary.uploader().destroy(oldPublicId, ObjectUtils.emptyMap());
            }

            // Upload new image
            Map uploadResult = cloudinary.uploader().upload(
                    newImage.getBytes(),
                    ObjectUtils.asMap(
                            "folder", "menu",
                            "resource_type", "image"
                    )
            );
            menu.setImageUrl(uploadResult.get("secure_url").toString());
            return menuRepository.save(menu);

        } catch (Exception e) {
            throw new RuntimeException("Failed to update menu image: " + e.getMessage());
        }
    }


    public List<Menu> getAllMenu() {
        return menuRepository.findAll();
    }


    public List<Menu> getAvailableMenu() {
        return menuRepository.findByAvailableTrue();
    }
    public List<Menu> getMenuByCategory(MenuCategory category){
       return menuRepository.findByCategoryAndAvailableTrue(category);
    }


    public void rateMenu(String menuId, int rating) {
        try {
            if (rating < 1 || rating > 5) {
                throw new RuntimeException("Rating must be between 1 and 5");
            }

            Menu menu = menuRepository.findById(menuId)
                    .orElseThrow(() -> new RuntimeException("Menu not found"));

            menu.setTotalRating(menu.getTotalRating() + rating);
            menu.setTotalUser(menu.getTotalUser() + 1);

            float avg =
                    (float) menu.getTotalRating() / menu.getTotalUser();

            menu.setRating(avg);

            menuRepository.save(menu);

        } catch (Exception e) {
            throw new RuntimeException("Failed to rate menu");
        }
    }

    // Helper method to extract Cloudinary public_id
    private String extractPublicId(String imageUrl) {
        String[] parts = imageUrl.split("/");
        String fileName = parts[parts.length - 1];
        String folder = parts[parts.length - 2];
        return folder + "/" + fileName.substring(0, fileName.lastIndexOf("."));
    }
}
