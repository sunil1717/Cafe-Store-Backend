package com.newonecafe.demo.controller;

import com.newonecafe.demo.model.Waiter;
import com.newonecafe.demo.service.WaiterService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

@RestController
@RequestMapping("/api/waiter")
@RequiredArgsConstructor
public class WaiterController {

    private final ObjectMapper objectMapper;
    private final WaiterService waiterService;

    @PostMapping(value = "/add", consumes = "multipart/form-data")
    public ResponseEntity<?> addWaiter(
            @RequestPart("waiter") String waiterJson,
            @RequestPart("profilePic") MultipartFile profilePic
    ) {

        try {

            Waiter waiter = objectMapper.readValue(waiterJson, Waiter.class);

            return ResponseEntity.ok(
                    waiterService.addWaiterWithImage(waiter, profilePic)
            );

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


    @PutMapping(value = "/{waiterId}/profile-pic", consumes = "multipart/form-data")
    public ResponseEntity<?> updateProfilePic(
            @PathVariable String waiterId,
            @RequestPart("profilePic") MultipartFile profilePic
    ) {
        return ResponseEntity.ok(
                waiterService.updateProfilePic(waiterId, profilePic)
        );
    }

    @DeleteMapping("/{waiterId}")
    public ResponseEntity<?> deleteWaiter(@PathVariable String waiterId) {

        waiterService.deleteWaiter(waiterId);
        return ResponseEntity.ok(Map.of("message", "Waiter deleted successfully"));
    }


    // LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {
        try {
            Waiter waiter = waiterService.login(
                    request.get("phoneNumber"),
                    request.get("password")
            );
            return ResponseEntity.ok(waiter);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", e.getMessage()
            ));
        }
    }

    // LOGOUT
    @PostMapping("/logout/{waiterId}")
    public ResponseEntity<?> logout(@PathVariable String waiterId) {
        try {
            waiterService.logout(waiterId);
            return ResponseEntity.ok(Map.of("message", "Logged out successfully"));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", e.getMessage()
            ));
        }
    }

    // UPDATE PASSWORD
    @PutMapping("/update-password/{waiterId}")
    public ResponseEntity<?> updatePassword(
            @PathVariable String waiterId,
            @RequestBody Map<String, String> request
    ) {
        try {
            waiterService.updatePassword(
                    waiterId,
                    request.get("oldPassword"),
                    request.get("newPassword")
            );
            return ResponseEntity.ok(Map.of("message", "Password updated successfully"));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/all-waiters")
    public ResponseEntity<?> getAllWaiter(){
     return ResponseEntity.ok( waiterService.getAllWaiterFromDb());
    }



}
