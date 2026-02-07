package fit.hutech.nguyentienthanh.services;

import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import fit.hutech.nguyentienthanh.entities.User;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class OAuthService extends DefaultOAuth2UserService {
    private final UserService userService;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        
        try {
            // Gọi method cha để lấy thông tin từ Google
            OAuth2User oAuth2User = super.loadUser(userRequest);
            log.info("✅ Đã lấy thông tin từ Google");

            // Lấy thông tin từ Google
            String email = oAuth2User.getAttribute("email");
            String name = oAuth2User.getAttribute("name");
            
            log.info("📧 Email từ Google: {}", email);
            log.info("👤 Tên từ Google: {}", name);

            if (email == null || email.isEmpty()) {
                log.error("❌ Email NULL hoặc rỗng!");
                throw new OAuth2AuthenticationException("Email not found from OAuth2 provider");
            }

            // Lưu hoặc cập nhật user vào database
            log.info("💾 Đang lưu user vào database...");
            userService.saveOauthUser(email, name);
            log.info("✅ Đã lưu user vào database");

            // Lấy user từ database để có đầy đủ roles
            log.info("🔍 Đang tìm user trong database...");
            User user = userService.findByEmail(email)
                    .orElseThrow(() -> {
                        log.error("❌ Không tìm thấy user sau khi lưu!");
                        return new OAuth2AuthenticationException("User not found after saving");
                    });

            log.info("✅ Tìm thấy user: {}", user.getUsername());
            log.info("🔐 User ID: {}", user.getId());
            log.info("📝 Authorities: {}", user.getAuthorities());

            // Tạo attributes map với thông tin đầy đủ
            Map<String, Object> attributes = new HashMap<>(oAuth2User.getAttributes());
            attributes.put("id", user.getId());
            attributes.put("username", user.getUsername());
            attributes.put("email", user.getEmail());

            // Return OAuth2User với authorities từ database
            return new org.springframework.security.oauth2.core.user.DefaultOAuth2User(
                    user.getAuthorities(), // Authorities từ database (USER, ADMIN...)
                    attributes,
                    "email" // Key attribute
            );
            
        } catch (Exception e) {
            log.error("❌❌❌ LỖI trong OAuth2 loadUser: {}", e.getMessage(), e);
            throw new OAuth2AuthenticationException("OAuth authentication failed: " + e.getMessage());
        }
    }
}