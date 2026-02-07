package fit.hutech.nguyentienthanh.utils;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Ưu tiên tìm ảnh trong thư mục source code (nơi upload lưu vào) để hiển thị ngay lập tức
        registry.addResourceHandler("/images/**")
                .addResourceLocations("file:///C:/nguyentienthanh-2280602949/src/main/resources/static/images/")
                .addResourceLocations("classpath:/static/images/");
        
        // Các resource tĩnh khác vẫn lấy từ classpath
        registry.addResourceHandler("/css/**")
                .addResourceLocations("classpath:/static/css/");
                
        registry.addResourceHandler("/js/**")
                .addResourceLocations("classpath:/static/js/");
    }
}
