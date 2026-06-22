package local.example.user_permission_management.repository;

import local.example.user_permission_management.domain.Users;
import java.util.List;
import java.util.Optional;

public interface UserRepository {
    void save(Users user);

    void update(Users user);

    void deleteById(long id);

    Optional<Users> findById(long id);

    Optional<Users> findByEmail(String email);

    Optional<Users> findByUserName(String userName);

    List<Users> findAll();

    List<Users> findAllWithLimitOffset(int offset, int limit);

    long countAll();

    List<Users> findAllByRoleId(Long roleId, int offset, int limit);

    long countByRoleId(Long roleId);

    void updateRoleId(long userId, Long roleId);

    List<Users> findAllByCircleId(Long circleId, int offset, int limit);

    long countByCircleId(Long circleId);

    void updateCircleId(long userId, Long circleId);

    List<Users> findAllBySearchWithLimitOffset(String keyword, int offset, int limit);

    long countAllBySearch(String keyword);

    boolean existByEmail(String email);

    boolean existByUserName(String userName);

    boolean existByUserNameAndIdNot(String userName, long id);

    boolean existByEmailAndIdNot(String email, long id);
}