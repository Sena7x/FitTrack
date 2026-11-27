
package com.fitTrack.FitTrack.controller;

import com.fitTrack.FitTrack.service.UsuarioService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.ui.Model;

@Controller
public class CadastroController {

    private final UsuarioService service;

    public CadastroController(UsuarioService service) {
        this.service = service;
    }

    @PostMapping("/cadastro")
    public String cadastrar(
            @RequestParam String nome,
            @RequestParam String email,
            @RequestParam String senha,
            Model model) {

        try {
            service.cadastrar(nome, email, senha);
            return "redirect:/login";

        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());
            return "cadastro";
        }
    }

    @PostMapping("/cadastrar-aluno")
    public String cadastrarAluno(
            @RequestParam String nome,
            @RequestParam String email,
            @RequestParam String senha,
            HttpSession session,
            Model model) {

        if (!"PERSONAL".equals(session.getAttribute("tipoConta"))
                || session.getAttribute("usuarioId") == null) {
            return "redirect:/login";
        }

        Long personalId = (Long) session.getAttribute("usuarioId");

        try {
            service.cadastrarAluno(nome, email, senha, personalId);
            model.addAttribute("sucesso", "Aluno cadastrado com sucesso!");

        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());

        } catch (SecurityException e) {
            return "redirect:/login";
        }

        return "cadastrar-aluno";
    }
}
