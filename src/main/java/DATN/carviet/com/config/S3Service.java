package DATN.carviet.com.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.core.async.AsyncRequestBody;
import software.amazon.awssdk.services.s3.S3AsyncClient;
import software.amazon.awssdk.services.s3.model.*;

import java.nio.ByteBuffer;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class S3Service {

    private final S3AsyncClient s3AsyncClient;
    private final String bucketName = "image-car-viet";

    public Mono<String> uploadFile(FilePart file, String folder) {
        String key = folder + "/" + UUID.randomUUID() + "_" + file.filename();

        String contentType = (file.headers().getContentType() != null)
                ? file.headers().getContentType().toString()
                : "application/octet-stream";

        return DataBufferUtils.join(file.content())
                .flatMap(dataBuffer -> {
                    byte[] bytes = new byte[dataBuffer.readableByteCount()];
                    dataBuffer.read(bytes);
                    DataBufferUtils.release(dataBuffer);

                    PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                            .bucket(bucketName)
                            .key(key)
                            .contentType(contentType)
                            .contentLength((long) bytes.length)
                            // .acl(ObjectCannedACL.PUBLIC_READ)
                            .build();

                    return Mono.fromFuture(
                            s3AsyncClient.putObject(
                                    putObjectRequest,
                                    AsyncRequestBody.fromBytes(bytes)
                            )
                    ).thenReturn("https://" + bucketName + ".s3.amazonaws.com/" + key);
                })
                .doOnError(e -> log.error("❌ Upload S3 thất bại: {}", e.getMessage()));
    }

    public Flux<String> uploadFiles(List<FilePart> files, String folder) {
        if (files.size() > 15) {
            return Flux.error(new IllegalArgumentException("Chỉ được upload tối đa 15 ảnh"));
        }
        return Flux.fromIterable(files)
                .flatMap(file -> uploadFile(file, folder));
    }

    /**
     * ✅ Xóa 1 file trên S3 theo URL hoặc key
     * @param fileUrl đường dẫn URL hoặc key của file trong S3
     */
    public Mono<Void> deleteFile(String fileUrl) {
        return Mono.defer(() -> {
            try {
                // Lấy key từ URL đầy đủ (vd: https://bucket.s3.amazonaws.com/folder/file.jpg)
                String key = extractKeyFromUrl(fileUrl);

                DeleteObjectRequest deleteRequest = DeleteObjectRequest.builder()
                        .bucket(bucketName)
                        .key(key)
                        .build();

                return Mono.fromFuture(s3AsyncClient.deleteObject(deleteRequest))
                        .doOnSuccess(resp -> log.info("🗑️ Đã xóa file khỏi S3: {}", key))
                        .doOnError(e -> log.error("❌ Lỗi khi xóa file khỏi S3: {}", e.getMessage()))
                        .then();
            } catch (Exception e) {
                log.error("❌ Lỗi khi xử lý xóa file: {}", e.getMessage());
                return Mono.error(e);
            }
        });
    }

    private String extractKeyFromUrl(String url) {
        String prefix = "https://" + bucketName + ".s3.amazonaws.com/";
        if (url.startsWith(prefix)) {
            return url.substring(prefix.length());
        }
        return url; // nếu người gọi truyền sẵn key
    }
}
