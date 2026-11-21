
package com.fitTrack.FitTrack.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
import com.fitTrack.FitTrack.repository.UsuarioRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {

    private final UsuarioRepository repository;

    public HomeController(UsuarioRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/cadastro")
    public String cadastro() {
        return "cadastro";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/cadastrar-aluno")
    public String cadastrarAluno(HttpSession session) {
        if (!"PERSONAL".equals(session.getAttribute("tipoConta"))
                || session.getAttribute("usuarioId") == null) {
            return "redirect:/login";
        }

        return "cadastrar-aluno";
    }

    @GetMapping("/meus-alunos")
    public String meusAlunos(HttpSession session, Model model) {

        if (session.getAttribute("usuarioId") == null ||
                !"PERSONAL".equals(session.getAttribute("tipoConta"))) {
            return "redirect:/login";
        }

        Long personalId = (Long) session.getAttribute("usuarioId");

        model.addAttribute("alunos",
                repository.findByPersonalIdAndTipoConta(personalId, "ALUNO"));

        return "meus-alunos";
    }

}
