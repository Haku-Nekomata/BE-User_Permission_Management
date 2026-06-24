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
import local.example.user_permission_management.rest.error.ForbiddenException;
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
        currentUser.setCreatedBy(SecurityService.getCurrentUserName().orElse("SYSTEM"));
        if (currentUser.getGender() == null) {
            currentUser.setGender(Gender.OTHER);
        }
        currentUser.setActive(true);
        this.userRepository.save(currentUser);
        return this.userMapper.userToUserResponse(currentUser);
    }

    @Override
    public UserResponse adminUpdate(long id, UpdateUserRequest req) {
        Users currentUser = findUserById(id);
        if (currentUser.isAdmin()) {
            throw new ForbiddenException("System administrator account cannot be modified");
        }
        validateUpdateUserRequest(id, req);
        currentUser.setUpdatedBy(SecurityService.getCurrentUserName().orElse("SYSTEM"));
        UpdateBasicInfo(currentUser, req.getEmail(), req.getUserName(), req.getGender(), req.getFullName());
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
        validateUpdateProfileRequest(id, req);
        Users currentUser = findUserById(id);
        currentUser.setUpdatedBy(SecurityService.getCurrentUserName().orElse("SYSTEM"));
        UpdateBasicInfo(currentUser, req.getEmail(), req.getUserName(), req.getGender(), req.getFullName());
        if (req.getPassword() != null && !req.getPassword().trim().isEmpty()) {
            currentUser.setPassword(passwordEncoder.encode(req.getPassword()));
        }
        if (req.getAvatar() != null && !req.getAvatar().trim().isEmpty()) {
            currentUser.setAvatar(req.getAvatar());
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
        Users currentUser = findUserById(id);
        if (currentUser.isAdmin()) {
            throw new ForbiddenException("System administrator account cannot be modified");
        }
        this.userRepository.deleteById(id);
    }

    @Override
    public Users getUserByUsername(String userName) {
        return this.userRepository.findByUserName(userName)
                .orElseThrow(() -> new NotFoundAlertException("Username or password is incorrect"));
    }

    @Override
    public PaginationResponse findAll(int page, int size, String search) {
        if (page < 1)
            page = 1;
        if (size < 1)
            size = 10;
        int offset = (page - 1) * size;
        List<Users> listUsers;
        long totalElements;
        if (search != null && !search.trim().isEmpty()) {
            String keyword = search.trim();
            listUsers = this.userRepository.findAllBySearchWithLimitOffset(keyword, offset, size);
            totalElements = this.userRepository.countAllBySearch(keyword);
        } else {
            listUsers = this.userRepository.findAllWithLimitOffset(offset, size);
            totalElements = this.userRepository.countAll();
        }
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

    private void validateUsername(String userName, Long userId) {
        if (userName == null || userName.trim().isEmpty()) {
            throw new BadRequestAlertException("Username cannot be blank");
        }
        if (userName.length() < 2 || userName.length() > 60) {
            throw new BadRequestAlertException("Username must be between 2 and 60 characters");
        }
        boolean exists;

        if (userId == null) {
            exists = userRepository.existByUserName(userName);
        } else {
            exists = userRepository.existByUserNameAndIdNot(userName, userId);
        }
        if (exists) {
            throw new BadRequestAlertException("Username in use");
        }
    }

    private void validateFullname(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new BadRequestAlertException("Full name cannot be blank");
        }
        if (fullName.length() < 5 || fullName.length() > 60) {
            throw new BadRequestAlertException("Full name must be between 5 and 60 characters");
        }
    }

    private void validateEmail(String email, Long userId) {
        if (email == null || email.trim().isEmpty()) {
            throw new BadRequestAlertException("Email cannot be blank");
        }
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new BadRequestAlertException("Invalid email address");
        }
        boolean exists;

        if (userId == null) {
            exists = userRepository.existByEmail(email);
        } else {
            exists = userRepository.existByEmailAndIdNot(email, userId);
        }
        if (exists) {
            throw new BadRequestAlertException("Email in use");
        }
    }

    private void validatePassword(String password, boolean isRequired) {

        if (password == null || password.trim().isEmpty()) {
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
        validateUsername(req.getUserName(), null);
        validateFullname(req.getFullName());
        validateEmail(req.getEmail(), null);
        validatePassword(req.getPassword(), true);
    }

    private void validateUpdateUserRequest(long id, UpdateUserRequest req) {
        validateUsername(req.getUserName(), id);
        validateFullname(req.getFullName());
        validateEmail(req.getEmail(), id);
    }

    private void validateUpdateProfileRequest(long id, UpdateProfileRequest req) {
        validateUsername(req.getUserName(), id);
        validateFullname(req.getFullName());
        validateEmail(req.getEmail(), id);
        validatePassword(req.getPassword(), false);
    }

    private void UpdateBasicInfo(Users currentUser, String email, String userName, Gender gender, String fullName) {
        if (email != null && !email.isBlank()) {
            currentUser.setEmail(email);
        }
        if (userName != null && !userName.isBlank()) {
            currentUser.setUserName(userName);
        }
        if (gender != null && gender != currentUser.getGender()) {
            currentUser.setGender(gender);
        }
        if (fullName != null && !fullName.isBlank()) {
            currentUser.setFullName(fullName);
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
    public void assignRoleToUser(long userId, Long roleId) {
        this.userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundAlertException("User not found with id: " + userId));
        this.roleRepository.findById(roleId)
                .orElseThrow(() -> new NotFoundAlertException("Role not found with id: " + roleId));
        this.userRepository.updateRoleId(userId, roleId);
    }

    @Override
    public void removeRoleFromUser(long userId, Long roleId) {
        this.userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundAlertException("User not found with id: " + userId));
        this.roleRepository.findById(roleId)
                .orElseThrow(() -> new NotFoundAlertException("Role not found with id: " + roleId));
        this.userRepository.updateRoleId(userId, null);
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

    @Override
    public void removeCircleFromUser(long userId, Long circleId) {
        this.userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundAlertException("User not found with id: " + userId));
        this.circleRepository.findById(circleId)
                .orElseThrow(() -> new NotFoundAlertException("Role not found with id: " + circleId));
        this.userRepository.updateCircleId(userId, null);
    }
}
