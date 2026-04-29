package iuh.student.www.user.service;

import iuh.student.www.shared.exception.AppException;
import iuh.student.www.user.dto.RegisterDTO;
import iuh.student.www.notification.service.EmailService;
import iuh.student.www.user.entity.User;
import iuh.student.www.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public User registerUser(RegisterDTO registerDTO) {
        // Check if email already exists
        if (userRepository.existsByEmail(registerDTO.getEmail())) {
            throw AppException.conflict("Email đã tồn tại trong hệ thống");
        }

        // Check if passwords match
        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            throw AppException.badRequest("Mật khẩu xác nhận không khớp");
        }

        // Validate email format
        if (!registerDTO.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw AppException.badRequest("Email không đúng định dạng");
        }

        // Validate full name
        if (registerDTO.getFullName() == null || registerDTO.getFullName().trim().isEmpty()) {
            throw AppException.badRequest("Họ tên không được để trống");
        }

        // Create new user
        User user = User.builder()
                .fullName(registerDTO.getFullName())
                .email(registerDTO.getEmail())
                .password(passwordEncoder.encode(registerDTO.getPassword()))
                .phone(registerDTO.getPhone())
                .address(registerDTO.getAddress())
                .role(User.Role.CUSTOMER)
                .enabled(true)   // Auto-enable (có thể thêm email verification sau)
                .build();

        User savedUser = userRepository.save(user);

        // Send welcome email
        emailService.sendWelcomeEmail(savedUser.getEmail(), savedUser.getFullName());

        return savedUser;
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<User> getAllCustomers() {
        return userRepository.findAllCustomers();
    }

    public User updateUser(Long id, User updatedUser) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Không tìm thấy người dùng với ID: " + id));

        // Validate full name
        if (updatedUser.getFullName() == null || updatedUser.getFullName().trim().isEmpty()) {
            throw AppException.badRequest("Họ tên không được để trống");
        }

        user.setFullName(updatedUser.getFullName());
        user.setPhone(updatedUser.getPhone());
        user.setAddress(updatedUser.getAddress());

        // Only admin can change role (nên kiểm tra quyền ở Controller/Service layer cao hơn)
        if (updatedUser.getRole() != null) {
            user.setRole(updatedUser.getRole());
        }

        if (updatedUser.getEnabled() != null) {
            user.setEnabled(updatedUser.getEnabled());
        }

        return userRepository.save(user);
    }

    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Không tìm thấy người dùng với ID: " + id));

        // Không cho xóa Admin
        if (user.getRole() == User.Role.ADMIN) {
            throw AppException.forbidden("Không thể xóa tài khoản Admin");
        }

        // Kiểm tra đơn hàng
        if (userRepository.hasOrders(id)) {
            throw AppException.conflict("Không thể xóa người dùng có đơn hàng. Vui lòng vô hiệu hóa tài khoản thay vì xóa.");
        }

        userRepository.delete(user);
    }

    public User toggleUserStatus(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Không tìm thấy người dùng với ID: " + id));

        if (user.getRole() == User.Role.ADMIN) {
            throw AppException.forbidden("Không thể thay đổi trạng thái tài khoản Admin");
        }

        user.setEnabled(!user.getEnabled());
        return userRepository.save(user);
    }

    public boolean hasOrders(Long userId) {
        return userRepository.hasOrders(userId);
    }

    public User createAdminUser(String fullName, String email, String password) {
        if (userRepository.existsByEmail(email)) {
            throw AppException.conflict("Email đã tồn tại");
        }

        User admin = User.builder()
                .fullName(fullName)
                .email(email)
                .password(passwordEncoder.encode(password))
                .role(User.Role.ADMIN)
                .enabled(true)
                .build();

        return userRepository.save(admin);
    }
}