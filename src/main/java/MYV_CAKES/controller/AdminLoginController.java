
package MYV_CAKES.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminLoginController {

    @Value("${admin.usuario:admin}")
    private String usuarioCorrecto;

    @Value("${admin.clave:CambiaEstaClave123!}")
    private String claveCorrecta;

    @GetMapping("/login")
    public String mostrarLogin() {
        return "admin-login";
    }

    @PostMapping("/login")
    public String iniciarSesion(
            @RequestParam String usuario,
            @RequestParam String clave,
            HttpServletRequest request,
            Model model) {

        if (usuarioCorrecto.equals(usuario)
                && claveCorrecta.equals(clave)) {

            HttpSession sesionAnterior = request.getSession(false);

            if (sesionAnterior != null) {
                sesionAnterior.invalidate();
            }

            HttpSession nuevaSesion = request.getSession(true);
            nuevaSesion.setAttribute("adminAutenticado", true);

            return "redirect:/admin";
        }

        model.addAttribute(
                "error",
                "Usuario o contraseña incorrectos."
        );

        return "admin-login";
    }

    @PostMapping("/logout")
    public String cerrarSesion(HttpSession session) {
        session.invalidate();
        return "redirect:/admin/login";
    }
}
