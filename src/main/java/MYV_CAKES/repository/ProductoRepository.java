
package MYV_CAKES.repository;

// Importaciones
import MYV_CAKES.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Repositorio para administrar los productos
@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

}
