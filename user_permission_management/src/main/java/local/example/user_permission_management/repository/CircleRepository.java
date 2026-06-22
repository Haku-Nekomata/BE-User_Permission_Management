package local.example.user_permission_management.repository;

import java.util.List;
import java.util.Optional;
import local.example.user_permission_management.domain.Circles;

public interface CircleRepository {
    void save(Circles circle);

    List<Circles> findAll();

    Optional<Circles> findById(long id);

    void update(Circles circle);

    void deleteById(long id);

    long countAll();

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String circleName, long id);
}
