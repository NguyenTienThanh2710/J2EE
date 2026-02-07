package fit.hutech.nguyentienthanh.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import fit.hutech.nguyentienthanh.entities.User;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomOidcUserService extends OidcUserService {

    private final UserService userService;

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        log.info("========================================");
        log.info("=== CustomOidcUserService.loadUser() ĐƯỢC GỌI ===");
        log.info("========================================");

        try {
            OidcUser oidcUser = super.loadUser(userRequest);
            log.info("✅ Đã lấy thông tin OIDC từ Google");

            String email = oidcUser.getEmail();
            String name = oidcUser.getFullName(); // hoặc oidcUser.getAttribute("name")

            log.info("📧 Email: {}", email);
            log.info("👤 Name: {}", name);

            if (email == null || email.isBlank()) {
                throw new OAuth2AuthenticationException(new OAuth2Error("email_not_found"),
                        "Email not found from Google");
            }

            // Lưu / cập nhật user
            userService.saveOauthUser(email, name);

            User user = userService.findByEmail(email)
                    .orElseThrow(() -> new OAuth2AuthenticationException(new OAuth2Error("user_not_found"),
                            "User not found after save"));

            log.info("User từ DB → username = {}, authorities = {}", user.getUsername(), user.getAuthorities());

            // Trả về OidcUser với authorities từ database
            return new org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser(
                    user.getAuthorities(),
                    oidcUser.getIdToken(),
                    oidcUser.getUserInfo(),
                    "email" // name attribute
            );

        } catch (Exception e) {
            log.error("LỖI trong CustomOidcUserService", e);
            throw new OAuth2AuthenticationException(new OAuth2Error("internal_error"), "OIDC authentication failed", e);
        }
    }
}