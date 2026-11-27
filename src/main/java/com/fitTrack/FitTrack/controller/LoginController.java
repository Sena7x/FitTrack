
package com.fitTrack.FitTrack.controller;

import com.fitTrack.FitTrack.model.Usuario;
import com.fitTrack.FitTrack.service.UsuarioService;
import com.fitTrack.FitTrack.service.FichaService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    private final UsuarioService service;
    private final FichaService fichaService;

    public LoginController(
            UsuarioService service,
            FichaService fichaService) {

        this.service = service;
        this.fichaService = fichaService;
    }

    @PostMapping("/login")
    public String login(
            @RequestParam String email,
            @RequestParam String senha,
            HttpSession session,
            Model model) {

        try {
            Usuario usuario = service.autenticar(email, senha);

            session.setAttribute("usuarioId", usuario.getId());
            session.setAttribute("tipoConta", usuario.getTipoConta());

            return "redirect:/painel";

        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());
            return "login";
        }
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

            model.addAttribute("fichas",
                    fichaService.listarPorAluno(alunoId));
        }

        return "painel";
    }

    @PostMapping("/sair")
    public String sair(HttpSession session) {

        session.invalidate();

        return "redirect:/login";
    }
}
