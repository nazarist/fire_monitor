package ua.edu.fires.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.edu.fires.dto.UserRegistrationDto;
import ua.edu.fires.dto.UserUpdateDto;
import ua.edu.fires.entity.Role;
import ua.edu.fires.entity.User;
import ua.edu.fires.repository.RoleRepository;
import ua.edu.fires.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    @Transactional
    public User registerUser(UserRegistrationDto dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException("username:Користувач з таким логіном вже існує");
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("email:Користувач з такою електронною адресою вже існує");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        user.setEmail(dto.getEmail());
        user.setFullName(dto.getFullName());
        user.setPhone(dto.getPhone());
        user.setCreatedAt(LocalDateTime.now());
        user.setIsActive(true);

        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new IllegalStateException("Роль ROLE_USER не знайдена"));
        user.addRole(userRole);

        User savedUser = userRepository.save(user);
        auditService.log(savedUser, "USER_REGISTERED", "User", savedUser.getId(), null, null);

        return savedUser;
    }

    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<User> findActiveUsers() {
        return userRepository.findByIsActiveTrue();
    }

    @Transactional(readOnly = true)
    public List<User> findUsersByRole(String roleName) {
        return userRepository.findByRoleName(roleName);
    }

    @Transactional
    public User updateUser(Long userId, UserUpdateDto dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Користувача не знайдено"));

        if (dto.getFullName() != null) {
            user.setFullName(dto.getFullName());
        }
        if (dto.getPhone() != null) {
            user.setPhone(dto.getPhone());
        }
        if (dto.getEmail() != null && !dto.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(dto.getEmail())) {
                throw new IllegalArgumentException("Ця електронна адреса вже використовується");
            }
            user.setEmail(dto.getEmail());
        }

        return userRepository.save(user);
    }

    @Transactional
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Користувача не знайдено"));

        if (!passwordEncoder.matches(oldPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Невірний поточний пароль");
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        auditService.log(user, "PASSWORD_CHANGED", "User", userId, null, null);
    }

    @Transactional
    public void updateLastLogin(String username) {
        userRepository.findByUsername(username).ifPresent(user -> {
            user.setLastLogin(LocalDateTime.now());
            userRepository.save(user);
        });
    }

    @Transactional
    public void toggleUserActive(Long userId, User admin) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Користувача не знайдено"));

        user.setIsActive(!user.getIsActive());
        userRepository.save(user);

        String action = user.getIsActive() ? "USER_ACTIVATED" : "USER_DEACTIVATED";
        auditService.log(admin, action, "User", userId, null, null);
    }

    @Transactional
    public void addRoleToUser(Long userId, String roleName, User admin) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Користувача не знайдено"));

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new IllegalArgumentException("Роль не знайдена"));

        user.addRole(role);
        userRepository.save(user);

        auditService.log(admin, "ROLE_ADDED", "User", userId, "Role: " + roleName, null);
    }

    @Transactional
    public void removeRoleFromUser(Long userId, String roleName, User admin) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Користувача не знайдено"));

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new IllegalArgumentException("Роль не знайдена"));

        user.removeRole(role);
        userRepository.save(user);

        auditService.log(admin, "ROLE_REMOVED", "User", userId, "Role: " + roleName, null);
    }
}
