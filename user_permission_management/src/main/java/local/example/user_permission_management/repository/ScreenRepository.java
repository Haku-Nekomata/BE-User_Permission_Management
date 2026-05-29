package local.example.user_permission_management.repository;

import java.util.List;
import java.util.Optional;
import local.example.user_permission_management.domain.Screens;

public interface ScreenRepository {

    List<Screens> findAll();

    List<Screens> findAllWithLimitOffset(int offset, int limit);

    long countAll();

    Optional<Screens> findById(long id);

    Optional<Screens> findByCode(String screenCode);
}
