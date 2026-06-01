package local.example.user_permission_management.service.impl;

import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import local.example.user_permission_management.domain.Users;
import local.example.user_permission_management.domain.enumeration.Gender;
import local.example.user_permission_management.repository.CircleRepository;
import local.example.user_permission_management.repository.RoleRepository;
import local.example.user_permission_management.repository.UserRepository;
import local.example.user_permission_management.rest.error.BadRequestAlertException;
import local.example.user_permission_management.rest.error.NotFoundAlertException;
import local.example.user_permission_management.security.SecurityService;
import local.example.user_permission_management.service.UserService;
import local.example.user_permission_management.service.dto.request.CreateUserRequest;
import local.example.user_permission_management.service.dto.request.UpdateProfileRequest;
import local.example.user_permission_management.service.dto.request.UpdateUserRequest;
import local.example.user_permission_management.service.dto.response.PaginationResponse;
import local.example.user_permission_management.service.dto.response.UserResponse;
import local.example.user_permission_management.service.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final CircleRepository circleRepository;

    public UserServiceImpl(
            UserRepository userRepository,
            UserMapper userMapper,
            PasswordEncoder passwordEncoder,
            RoleRepository roleRepository,
            CircleRepository circleRepository) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.roleRepository = roleRepository;
        this.circleRepository = circleRepository;
    }

    @Override
    public UserResponse save(CreateUserRequest req) {
        validateCreateUserRequest(req);
        Users currentUser = this.userMapper.createUserRequestToUser(req);
        currentUser.setPassword(this.passwordEncoder.encode(currentUser.getPassword()));
        currentUser.setCreatedBy(SecurityService.getCurrentUserLogin().orElse("SYSTEM"));
        if (currentUser.getGender() == null) {
            currentUser.setGender(Gender.OTHER);
        }
        currentUser.setActive(true);
        this.userRepository.save(currentUser);
        return this.userMapper.userToUserResponse(currentUser);
    }

    @Override
    public UserResponse adminUpdate(long id, UpdateUserRequest req) {
        validateUpdateUserRequest(req);
        Users currentUser = findUserById(id);
        currentUser.setUpdatedBy(SecurityService.getCurrentUserLogin().orElse("SYSTEM"));
        UpdateBasicInfo(currentUser, req.getEmail(), req.getUsername(), req.getGender());
        if (req.isResetPassword()) {
            currentUser.setPassword(passwordEncoder.encode("123456789"));
        }
        currentUser.setActive(req.isActive());
        this.userRepository.update(currentUser);
        Users updatedUser = findUserById(id);
        return this.userMapper.userToUserResponse(updatedUser);
    }

    @Override
    public UserResponse updateProfile(long id, UpdateProfileRequest req) {
        validateUpdateProfileRequest(req);
        Users currentUser = findUserById(id);
        currentUser.setUpdatedBy(SecurityService.getCurrentUserLogin().orElse("SYSTEM"));
        UpdateBasicInfo(currentUser, req.getEmail(), req.getUsername(), req.getGender());
        if (req.getPassword() != null && !req.getPassword().trim().isEmpty()) {
            currentUser.setPassword(passwordEncoder.encode(req.getPassword()));
        }
        this.userRepository.update(currentUser);
        return this.userMapper.userToUserResponse(currentUser);
    }

    private Users findUserById(long id) {
        return this.userRepository.findById(id)
                .orElseThrow(() -> new NotFoundAlertException("User not found"));
    }

    @Override
    public UserResponse findOne(long id) {
        Users user = findUserById(id);
        return this.userMapper.userToUserResponse(user);
    }

    @Override
    public void delete(long id) {
        findUserById(id);
        this.userRepository.deleteById(id);
    }

    @Override
    public Users getUserByUsername(String userName) {
        return this.userRepository.findByUserName(userName)
                .orElseThrow(() -> new NotFoundAlertException("Username or password is incorrect"));
    }

    @Override
    public PaginationResponse findAll(int page, int size) {
        if (page < 1)
            page = 1;
        if (size < 1)
            size = 10;
        int offset = (page - 1) * size;
        List<Users> listUsers = this.userRepository.findAllWithLimitOffset(offset, size);
        long totalElements = this.userRepository.countAll();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        PaginationResponse.Meta meta = new PaginationResponse.Meta();
        meta.setPage(page);
        meta.setSize(size);
        meta.setTotalElements(totalElements);
        meta.setTotalPages(totalPages);
        List<UserResponse> usersDtoList = listUsers.stream()
                .map(item -> this.userMapper.userToUserResponse(item))
                .toList();
        PaginationResponse res = new PaginationResponse();
        res.setMeta(meta);
        res.setResult(usersDtoList);
        return res;
    }

    private void validateUsername(String username, boolean isRequired) {
        if (username == null || username.trim().isEmpty()) {
            if (isRequired) {
                throw new BadRequestAlertException("Username cannot be blank");
            }
            return;
        }
        if (username.length() < 2 || username.length() > 256) {
            throw new BadRequestAlertException("Username must be between 2 and 256 characters");
        }
    }

    private void validateEmail(String email, boolean isRequired) {
        if (email == null || email.trim().isEmpty()) {
            if (isRequired) {
                throw new BadRequestAlertException("Email cannot be blank");
            }
            return;
        }
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new BadRequestAlertException("Email is invalid");
        }
    }

    private void validatePassword(String password, boolean isRequired) {
        if (password == null || password.isEmpty()) {
            if (isRequired) {
                throw new BadRequestAlertException("Password cannot be blank");
            }
            return;
        }
        if (password.length() < 8 || password.length() > 60) {
            throw new BadRequestAlertException("Password must be between 8 and 60 characters");
        }
    }

    private void validateCreateUserRequest(CreateUserRequest req) {
        validateUsername(req.getUsername(), true);
        validateEmail(req.getEmail(), true);
        validatePassword(req.getPassword(), true);
    }

    private void validateUpdateUserRequest(UpdateUserRequest req) {
        validateUsername(req.getUsername(), false);
        validateEmail(req.getEmail(), false);
    }

    private void validateUpdateProfileRequest(UpdateProfileRequest req) {
        validateUsername(req.getUsername(), false);
        validateEmail(req.getEmail(), false);
        validatePassword(req.getPassword(), false);
    }

    private void UpdateBasicInfo(Users currentUser, String email, String username, Gender gender) {
        if (email != null && !email.isBlank()) {
            currentUser.setEmail(email);
        }
        if (username != null && !username.isBlank()) {
            currentUser.setUsername(username);
        }
        if (gender != null && gender != currentUser.getGender()) {
            currentUser.setGender(gender);
        }
    }

    @Override
    public PaginationResponse findByRoleId(Long roleId, int page, int size) {
        if (page < 1)
            page = 1;
        if (size < 1)
            size = 10;
        int offset = (page - 1) * size;
        List<Users> listUsers = this.userRepository.findAllByRoleId(roleId, offset, size);
        long totalElements = this.userRepository.countByRoleId(roleId);
        int totalPages = (int) Math.ceil((double) totalElements / size);
        PaginationResponse.Meta meta = new PaginationResponse.Meta();
        meta.setPage(page);
        meta.setSize(size);
        meta.setTotalElements(totalElements);
        meta.setTotalPages(totalPages);
        List<UserResponse> usersDtoList = listUsers.stream()
                .map(this.userMapper::userToUserResponse)
                .toList();
        PaginationResponse res = new PaginationResponse();
        res.setMeta(meta);
        res.setResult(usersDtoList);
        return res;
    }

    @Override
    public void assignRoleToUser(long userId, long roleId) {
        this.userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundAlertException("User not found with id: " + userId));
        this.roleRepository.findById(roleId)
                .orElseThrow(() -> new NotFoundAlertException("Role not found with id: " + roleId));
        this.userRepository.updateRoleId(userId, roleId);
    }

    @Override
    public PaginationResponse findByCircleId(Long circleId, int page, int size) {
        if (page < 1)
            page = 1;
        if (size < 1)
            size = 10;
        int offset = (page - 1) * size;
        List<Users> listUsers = this.userRepository.findAllByCircleId(circleId, offset, size);
        long totalElements = this.userRepository.countByCircleId(circleId);
        int totalPages = (int) Math.ceil((double) totalElements / size);
        PaginationResponse.Meta meta = new PaginationResponse.Meta();
        meta.setPage(page);
        meta.setSize(size);
        meta.setTotalElements(totalElements);
        meta.setTotalPages(totalPages);
        List<UserResponse> usersDtoList = listUsers.stream()
                .map(this.userMapper::userToUserResponse)
                .toList();
        PaginationResponse res = new PaginationResponse();
        res.setMeta(meta);
        res.setResult(usersDtoList);
        return res;
    }

    @Override
    public void assignCircleToUser(Long userId, Long circleId) {
        this.userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundAlertException("User not found with id: " + userId));
        this.circleRepository.findById(circleId)
                .orElseThrow(() -> new NotFoundAlertException("Circle not found with id: " + circleId));
        this.userRepository.updateCircleId(userId, circleId);
    }
}
