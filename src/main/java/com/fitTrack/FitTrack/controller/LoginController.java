
package com.fitTrack.FitTrack.controller;

import com.fitTrack.FitTrack.model.Usuario;
import com.fitTrack.FitTrack.repository.UsuarioRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import com.fitTrack.FitTrack.repository.FichaRepository;

@Controller
public class LoginController {

    private final UsuarioRepository repository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final FichaRepository fichaRepository;

    public LoginController(UsuarioRepository repository, FichaRepository fichaRepository) {
        this.repository = repository;
        this.fichaRepository = fichaRepository;
    }

    @PostMapping("/login")
    public String login(
            @RequestParam String email,
            @RequestParam String senha,
            HttpSession session,
            Model model) {

        if (email.isBlank() || senha.isBlank()) {
            model.addAttribute("erro", "Preencha todos os campos.");
            return "login";
        }

        Usuario usuario = repository.findByEmail(email).orElse(null);

        if (usuario == null || !encoder.matches(senha, usuario.getSenha())) {
            model.addAttribute("erro", "E-mail ou senha incorretos.");
            return "login";
        }

        session.setAttribute("usuarioId", usuario.getId());
        session.setAttribute("tipoConta", usuario.getTipoConta());

        return "redirect:/painel";
    }

    @GetMapping("/painel")
    public String painel(HttpSession session, Model model) {

        if (session.getAttribute("usuarioId") == null) {
            return "redirect:/login";
        }

        String tipoConta = (String) session.getAttribute("tipoConta");
        model.addAttribute("tipoConta", tipoConta);

        if ("ALUNO".equals(tipoConta)) {
            Long alunoId = (Long) session.getAttribute("usuarioId");
            model.addAttribute("fichas", fichaRepository.findByAlunoId(alunoId));
        }

        return "painel";
    }

    @PostMapping("/sair")
    public String sair(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

}
