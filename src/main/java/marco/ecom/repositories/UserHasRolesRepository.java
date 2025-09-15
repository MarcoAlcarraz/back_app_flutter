package marco.ecom.repositories;

import marco.ecom.models.UserHasRoles;
import marco.ecom.models.id.UserRoleId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserHasRolesRepository extends JpaRepository<UserHasRoles, UserRoleId> {
}
