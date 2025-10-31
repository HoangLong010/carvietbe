//package DATN.carviet.com.config;
//
//import org.springframework.context.annotation.Configuration;
//import org.springframework.web.reactive.config.CorsRegistry;
//import org.springframework.web.reactive.config.WebFluxConfigurer;
//
//@Configuration
//public class CorsWebConfig implements WebFluxConfigurer {
//    @Override
//    public void addCorsMappings(CorsRegistry registry) {
//        registry.addMapping("/**") // Áp dụng cho tất cả các đường dẫn API
//                .allowedOrigins("http://localhost:52812") // Đặt chính xác origin của Angular app của bạn
//                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // Các phương thức HTTP được phép
//                .allowedHeaders("*") // Cho phép tất cả các header (ví dụ: Authorization)
//                .allowCredentials(true) // Cho phép gửi cookies, header Authorization, v.v.
//                .maxAge(3600); // Thời gian preflight request có thể được cache (giây)
//    }
//}
