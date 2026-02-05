package com.newonecafe.demo.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.newonecafe.demo.model.Waiter;
import com.newonecafe.demo.repo.WaiterRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class WaiterService {

    private final WaiterRepository waiterRepository;
    private final Cloudinary cloudinary;

    public Waiter addWaiterWithImage(Waiter waiter, MultipartFile profilePic) {

        try {

            Map uploadResult = cloudinary.uploader().upload(
                    profilePic.getBytes(),
                    ObjectUtils.asMap(
                            "folder", "waiters",
                            "resource_type", "image"
                    )
            );


            waiter.setProfilePic(uploadResult.get("secure_url").toString());

        } catch (Exception e) {
            throw new RuntimeException("Image upload failed", e);
        }



        waiter.setTodayServedOrders(0);
        waiter.setRating(0);
        waiter.setTotalRating(0);
        waiter.setTotalUser(0);

        return waiterRepository.save(waiter);
    }
    public Waiter updateProfilePic(String waiterId, MultipartFile newProfilePic) {

        Waiter waiter = waiterRepository.findById(waiterId)
                .orElseThrow(() -> new RuntimeException("Waiter not found"));

        try {

            if (waiter.getProfilePic() != null && !waiter.getProfilePic().isEmpty()) {
                String oldPublicId = extractPublicId(waiter.getProfilePic());
                cloudinary.uploader().destroy(oldPublicId, ObjectUtils.emptyMap());
            }


            Map uploadResult = cloudinary.uploader().upload(
                    newProfilePic.getBytes(),
                    ObjectUtils.asMap(
                            "folder", "waiters",
                            "resource_type", "image"
                    )
            );


            waiter.setProfilePic(uploadResult.get("secure_url").toString());

              Waiter waiter1=waiterRepository.save(waiter);
              waiter1.setPassword(null);
              return waiter1;


        } catch (Exception e) {
            throw new RuntimeException("Failed to update profile picture", e);
        }
    }

    public void deleteWaiter(String waiterId) {

        Waiter waiter = waiterRepository.findById(waiterId)
                .orElseThrow(() -> new RuntimeException("Waiter not found"));

        try {

            if (waiter.getProfilePic() != null && !waiter.getProfilePic().isEmpty()) {
                String publicId = extractPublicId(waiter.getProfilePic());
                cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
            }


            waiterRepository.deleteById(waiterId);

        } catch (Exception e) {
            throw new RuntimeException("Failed to delete waiter", e);
        }
    }

    // LOGIN
    public Waiter login(String phone, String password) {

        Waiter waiter = waiterRepository.findByPhoneNumber(phone)
                .orElseThrow(() -> new RuntimeException("Waiter not found"));

        if (!waiter.getPassword().equals(password)) {
            throw new RuntimeException("Invalid password");
        }

        // Mark waiter available on login
        waiter.setAvailable(true);
        waiterRepository.save(waiter);

        waiter.setPassword(null);
        return waiter;
    }

    // LOGOUT
    public void logout(String waiterId) {
        Waiter waiter = waiterRepository.findById(waiterId)
                .orElseThrow(() -> new RuntimeException("Waiter not found"));

        // Mark waiter not available
        waiter.setAvailable(false);
        waiterRepository.save(waiter);
    }

    // UPDATE PASSWORD
    public void updatePassword(String waiterId, String oldPassword, String newPassword) {

        Waiter waiter = waiterRepository.findById(waiterId)
                .orElseThrow(() -> new RuntimeException("Waiter not found"));

        if (!waiter.getPassword().equals(oldPassword)) {
            throw new RuntimeException("Old password incorrect");
        }

        waiter.setPassword(newPassword);
        waiterRepository.save(waiter);
    }






    private String extractPublicId(String imageUrl) {
        String[] parts = imageUrl.split("/");
        String fileName = parts[parts.length - 1]; // abc.jpg
        String folder = parts[parts.length - 2];   // waiters
        return folder + "/" + fileName.substring(0, fileName.lastIndexOf("."));
    }


    public List<Waiter> getAllWaiterFromDb() {
       return waiterRepository.findAll();

    }
    public void rateWaiter(String waiterId, int rating) {
        try {
            if (rating < 1 || rating > 5) {
                throw new RuntimeException("Rating must be between 1 and 5");
            }

            Waiter waiter = waiterRepository.findById(waiterId)
                    .orElseThrow(() -> new RuntimeException("Waiter not found"));

            waiter.setTotalRating(waiter.getTotalRating() + rating);
            waiter.setTotalUser(waiter.getTotalUser() + 1);

            double avg =
                    (double) waiter.getTotalRating() / waiter.getTotalUser();

            waiter.setRating(avg);

            waiterRepository.save(waiter);

        } catch (Exception e) {
            throw new RuntimeException("Failed to rate waiter");
        }
    }
}
