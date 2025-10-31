package DATN.carviet.com.application.command.response;

import lombok.Data;

@Data
public class ImageUploadResponse {
    private String carId;
    private String imageUrl;

    public ImageUploadResponse(String carId, String imageUrl) {
        this.carId = carId;
        this.imageUrl = imageUrl;
    }

}
