
package MYV_CAKES.service;

// Importaciones
import MYV_CAKES.model.Producto;
import MYV_CAKES.repository.ProductoRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

// Servicio encargado de administrar los productos
@Service
public class ProductoService {

    private final ProductoRepository productoRepository;

    // Conectar el servicio con el repositorio
    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    // Obtener todos los productos
    public List<Producto> listarProductos() {
        return productoRepository.findAll();
    }

    // Guardar un producto nuevo o actualizar uno existente
    public Producto guardarProducto(Producto producto) {
        return productoRepository.save(producto);
    }

    // Buscar un producto por su identificador
    public Optional<Producto> buscarProducto(Long id) {
        return productoRepository.findById(id);
    }

    // Eliminar un producto
    public void eliminarProducto(Long id) {
        productoRepository.deleteById(id);
    }

}
