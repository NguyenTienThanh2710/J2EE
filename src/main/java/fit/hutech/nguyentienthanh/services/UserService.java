package fit.hutech.nguyentienthanh.services;

import fit.hutech.nguyentienthanh.entities.User;
import fit.hutech.nguyentienthanh.repositories.IUserRepository;
import fit.hutech.nguyentienthanh.repositories.IRoleRepository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import fit.hutech.nguyentienthanh.constants.Provider;

@Service
@RequiredArgsConstructor
@Transactional(isolation = Isolation.SERIALIZABLE, rollbackFor = { Exception.class, Throwable.class })
@Slf4j
public class UserService implements UserDetailsService {
    private final IUserRepository userRepository;
    private final IRoleRepository roleRepository;

    public boolean existsByUsername(String username) {
        return userRepository.findByUsername(username).isPresent();
    }

    public boolean existsByEmail(String email) {
        return userRepository.findByEmail(email).isPresent();
    }

    public boolean existsByPhone(String phone) {
        return userRepository.existsByPhone(phone);
    }

    @Transactional
    public void registerNewUser(@NotNull User user) {
        user.setPassword(new BCryptPasswordEncoder().encode(user.getPassword()));
        user.setProvider(Provider.LOCAL.value); // Set default provider
        userRepository.save(user);

        // Add default role immediately
        roleRepository.findByName("USER").ifPresent(role -> {
            user.getRoles().add(role);
            userRepository.save(user);
        });
    }

    @Transactional(isolation = Isolation.SERIALIZABLE, rollbackFor = { Exception.class, Throwable.class })
    public void save(@NotNull User user) {
        user.setPassword(new BCryptPasswordEncoder().encode(user.getPassword()));
        userRepository.save(user);
    }

    public Optional<User> findByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword())
                .authorities(user.getAuthorities())
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(false)
                .build();
    }

    public void setDefaultRole(String username) {
        userRepository.findByUsername(username).ifPresent(user -> {
            roleRepository.findByName("USER").ifPresent(user.getRoles()::add);
            userRepository.save(user);
        });
    }

    @Transactional
    public void saveOauthUser(String email, @NotNull String username) {
        log.info("========================================");
        log.info("=== saveOauthUser() ĐƯỢC GỌI ===");
        log.info("📧 Email: {}", email);
        log.info("👤 Username: {}", username);
        log.info("========================================");

        if (email == null || email.isEmpty()) {
            log.error("❌ Email is NULL hoặc rỗng!");
            throw new IllegalArgumentException("Email cannot be null");
        }

        // Kiểm tra user đã tồn tại chưa
        Optional<User> existingUser = userRepository.findByEmail(email);
        if (existingUser.isPresent()) {
            log.info("ℹ️ User đã tồn tại với email: {}", email);
            log.info("   Username: {}", existingUser.get().getUsername());
            log.info("   ID: {}", existingUser.get().getId());
            return;
        }

        // Tạo username unique
        String finalUsername = (username != null && !username.isEmpty())
                ? username.split(" ")[0].toLowerCase()
                : email.split("@")[0];

        log.info("🔄 Username ban đầu: {}", finalUsername);

        int count = 1;
        String baseUsername = finalUsername;
        while (userRepository.findByUsername(finalUsername).isPresent()) {
            finalUsername = baseUsername + count++;
            log.info("   Username '{}' đã tồn tại, thử: {}", baseUsername, finalUsername);
        }

        log.info("✅ Username cuối cùng: {}", finalUsername);

        // Tạo user mới
        var user = User.builder()
                .username(finalUsername)
                .email(email)
                .password(new BCryptPasswordEncoder().encode(UUID.randomUUID().toString()))
                .provider(Provider.GOOGLE.value)
                .build();

        log.info("👤 Đã tạo User object");

        // Thêm role USER
        log.info("🔍 Đang tìm role USER trong database...");
        var userRole = roleRepository.findByName("USER")
                .orElseThrow(() -> {
                    log.error("❌❌❌ KHÔNG TÌM THẤY ROLE 'USER' TRONG DATABASE!");
                    log.error("Vui lòng chạy SQL: INSERT INTO role (id, name) VALUES (2, 'USER');");
                    return new RuntimeException("Role USER not found in database");
                });

        log.info("✅ Tìm thấy role: {}", userRole.getName());

        user.getRoles().add(userRole);
        log.info("📝 Đã thêm role USER vào user");

        // Lưu vào database
        log.info("💾 Đang lưu user vào database...");
        User savedUser = userRepository.save(user);
        log.info("✅✅✅ ĐÃ LƯU USER VÀO DATABASE THÀNH CÔNG!");
        log.info("   ID: {}", savedUser.getId());
        log.info("   Username: {}", savedUser.getUsername());
        log.info("   Email: {}", savedUser.getEmail());
        log.info("   Provider: {}", savedUser.getProvider());
        log.info("   Roles: {}", savedUser.getRoles());
        log.info("========================================");
    }
}