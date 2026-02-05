package com.newonecafe.demo.controller;


import com.newonecafe.demo.model.Menu;
import com.newonecafe.demo.service.MenuService;
import com.newonecafe.demo.subModel.MenuCategory;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/api/menu")
@RequiredArgsConstructor
public class MenuController {
    private final MenuService menuService;
    private final ObjectMapper objectMapper;

    // Add menu item with image
    @PostMapping(value = "/add", consumes = "multipart/form-data")
    public ResponseEntity<?> addMenu(
            @RequestPart("menu") String menuJson,
            @RequestPart(value = "image", required = false) MultipartFile image
    ) {
        try {
            Menu menu = objectMapper.readValue(menuJson, Menu.class);
            return ResponseEntity.ok(menuService.addMenu(menu, image));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Delete menu
    @DeleteMapping("/{menuId}")
    public ResponseEntity<?> deleteMenu(@PathVariable String menuId) {
        try {
            menuService.deleteMenu(menuId);
            return ResponseEntity.ok("Menu item deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Update availability
    @PutMapping("/{menuId}/availability")
    public ResponseEntity<?> updateAvailability(
            @PathVariable String menuId

    ) {
        try {
            return ResponseEntity.ok(menuService.updateAvailability(menuId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Update menu image
    @PutMapping(value = "/{menuId}/image", consumes = "multipart/form-data")
    public ResponseEntity<?> updateImage(
            @PathVariable String menuId,
            @RequestPart("image") MultipartFile image
    ) {
        try {
            return ResponseEntity.ok(menuService.updateImage(menuId, image));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    // GET ALL MENU
    @GetMapping("/all")
    public ResponseEntity<?> getAllMenu() {
        try {
            return ResponseEntity.ok(menuService.getAllMenu());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // GET AVAILABLE MENU ONLY
    @GetMapping("/available")
    public ResponseEntity<?> getAvailableMenu() {
        try {
            return ResponseEntity.ok(menuService.getAvailableMenu());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    @GetMapping("/category")
    public ResponseEntity<?> getAvailableMenuByCategory(@RequestParam MenuCategory category) {
        try {
            return ResponseEntity.ok(menuService.getMenuByCategory(category));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

}
