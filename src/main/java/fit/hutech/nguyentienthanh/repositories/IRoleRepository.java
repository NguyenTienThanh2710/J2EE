package fit.hutech.nguyentienthanh.repositories;

import fit.hutech.nguyentienthanh.entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IRoleRepository extends JpaRepository<Role, Long> {
    Role findRoleById(Long id);

    java.util.Optional<Role> findByName(String name);
}
