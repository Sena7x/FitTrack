package com.fitTrack.FitTrack.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.ui.Model;

import com.fitTrack.FitTrack.service.UsuarioService;
import com.fitTrack.FitTrack.model.Usuario;

import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {

    private final UsuarioService service;

    public HomeController(UsuarioService service) {
        this.service = service;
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

        model.addAttribute("alunos", service.listarAlunos(personalId));

        return "meus-alunos";
    }

    @GetMapping("/meus-dados")
    public String meusDados(HttpSession session, Model model) {

        if (session.getAttribute("usuarioId") == null) {
            return "redirect:/login";
        }

        Long usuarioId = (Long) session.getAttribute("usuarioId");

        try {
            Usuario usuario = service.consultarDados(usuarioId);

            model.addAttribute("usuario", usuario);

            return "meus-dados";

        } catch (SecurityException e) {
            session.invalidate();
            return "redirect:/login";
        }
    }

    @GetMapping("/atualizar-dados")
    public String atualizarDados(HttpSession session, Model model) {

        if (session.getAttribute("usuarioId") == null) {
            return "redirect:/login";
        }

        Long usuarioId = (Long) session.getAttribute("usuarioId");

        try {
            Usuario usuario = service.consultarDados(usuarioId);

            model.addAttribute("usuario", usuario);

            return "atualizar-dados";

        } catch (SecurityException e) {
            session.invalidate();
            return "redirect:/login";
        }
    }

    @PostMapping("/atualizar-dados")
    public String salvarDados(
            @RequestParam String nome,
            @RequestParam String email,
            @RequestParam String senhaAtual,
            @RequestParam(required = false) String novaSenha,
            HttpSession session,
            Model model) {

        if (session.getAttribute("usuarioId") == null) {
            return "redirect:/login";
        }

        Long usuarioId = (Long) session.getAttribute("usuarioId");

        try {
            service.atualizarDados(usuarioId, nome, email,
                    senhaAtual, novaSenha);

            return "redirect:/meus-dados?sucesso=true";

        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());

            return atualizarDados(session, model);

        } catch (SecurityException e) {
            session.invalidate();
            return "redirect:/login";
        }
    }
}


