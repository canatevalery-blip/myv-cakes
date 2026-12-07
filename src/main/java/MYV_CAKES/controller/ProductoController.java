
package MYV_CAKES.controller;

import MYV_CAKES.model.Producto;
import MYV_CAKES.service.ProductoService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Controller
@RequestMapping("/admin/productos")
public class ProductoController {

    private final ProductoService productoService;

    @Value("${app.upload.dir:uploads}")
    private String directorioImagenes;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    public String mostrarProductos(Model model) {
        model.addAttribute("productos", productoService.listarProductos());
        model.addAttribute("producto", new Producto());
        return "productos";
    }

    @PostMapping("/guardar")
    public String guardarProducto(
            @ModelAttribute Producto producto,
            @RequestParam("archivo") MultipartFile archivo,
            RedirectAttributes redirectAttributes) {

        try {
            if (!archivo.isEmpty()) {

                String tipo = archivo.getContentType();

                if (tipo == null || !tipo.startsWith("image/")) {
                    redirectAttributes.addFlashAttribute(
                            "error", "Selecciona un archivo de imagen válido."
                    );
                    return "redirect:/admin/productos";
                }

                String nombreOriginal = archivo.getOriginalFilename();

                if (nombreOriginal == null || !nombreOriginal.contains(".")) {
                    redirectAttributes.addFlashAttribute(
                            "error", "La imagen debe tener una extensión válida."
                    );
                    return "redirect:/admin/productos";
                }

                String extension = nombreOriginal.substring(
                        nombreOriginal.lastIndexOf(".")
                ).toLowerCase();

                if (!extension.matches("\\.(jpg|jpeg|png|webp|gif)")) {
                    redirectAttributes.addFlashAttribute(
                            "error", "Formatos permitidos: JPG, JPEG, PNG, WEBP y GIF."
                    );
                    return "redirect:/admin/productos";
                }

                Path carpeta = Paths.get(directorioImagenes)
                        .toAbsolutePath()
                        .normalize();

                Files.createDirectories(carpeta);

                String nombreArchivo = UUID.randomUUID() + extension;
                Path destino = carpeta.resolve(nombreArchivo).normalize();

                if (!destino.startsWith(carpeta)) {
                    redirectAttributes.addFlashAttribute(
                            "error", "No se pudo guardar la imagen."
                    );
                    return "redirect:/admin/productos";
                }

                Files.copy(archivo.getInputStream(), destino);

                producto.setImagen("/uploads/" + nombreArchivo);
            }

            productoService.guardarProducto(producto);

            redirectAttributes.addFlashAttribute(
                    "mensaje", "Producto guardado correctamente."
            );

        } catch (IOException e) {
            redirectAttributes.addFlashAttribute(
                    "error", "No se pudo guardar la fotografía. Inténtalo nuevamente."
            );
        }

        return "redirect:/admin/productos";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminarProducto(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        productoService.eliminarProducto(id);

        redirectAttributes.addFlashAttribute(
                "mensaje", "Producto eliminado correctamente."
        );

        return "redirect:/admin/productos";
    }
}
