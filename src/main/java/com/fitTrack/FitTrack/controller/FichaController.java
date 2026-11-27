package com.fitTrack.FitTrack.controller;

import com.fitTrack.FitTrack.model.Ficha;
import com.fitTrack.FitTrack.service.FichaService;
import com.fitTrack.FitTrack.service.UsuarioService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class FichaController {

    private final FichaService fichaService;
    private final UsuarioService usuarioService;

    public FichaController(
            FichaService fichaService,
            UsuarioService usuarioService) {

        this.fichaService = fichaService;
        this.usuarioService = usuarioService;
    }

    @GetMapping("/minhas-fichas")
    public String minhasFichas(HttpSession session, Model model) {

        if (session.getAttribute("usuarioId") == null ||
                !"PERSONAL".equals(session.getAttribute("tipoConta"))) {
            return "redirect:/login";
        }

        Long personalId = (Long) session.getAttribute("usuarioId");

        model.addAttribute("fichas",
                fichaService.listarPorPersonal(personalId));

        return "minhas-fichas";
    }

    @GetMapping("/criar-ficha")
    public String criarFicha(HttpSession session, Model model) {

        if (session.getAttribute("usuarioId") == null ||
                !"PERSONAL".equals(session.getAttribute("tipoConta"))) {
            return "redirect:/login";
        }

        Long personalId = (Long) session.getAttribute("usuarioId");

        model.addAttribute("alunos",
                usuarioService.listarAlunos(personalId));

        return "criar-ficha";
    }

    @PostMapping("/criar-ficha")
    public String salvarFicha(
            @RequestParam String nome,
            @RequestParam Long alunoId,
            HttpSession session,
            Model model) {

        if (session.getAttribute("usuarioId") == null ||
                !"PERSONAL".equals(session.getAttribute("tipoConta"))) {
            return "redirect:/login";
        }

        Long personalId = (Long) session.getAttribute("usuarioId");

        try {
            fichaService.criarFicha(nome, alunoId, personalId);

            model.addAttribute("sucesso", "Ficha cadastrada com sucesso!");

        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());

        } catch (SecurityException e) {
            return "redirect:/login";
        }

        model.addAttribute("alunos",
                usuarioService.listarAlunos(personalId));

        return "criar-ficha";
    }

    @GetMapping("/adicionar-exercicio/{id}")
    public String adicionarExercicio(
            @PathVariable Long id,
            HttpSession session,
            Model model) {

        if (session.getAttribute("usuarioId") == null ||
                !"PERSONAL".equals(session.getAttribute("tipoConta"))) {
            return "redirect:/login";
        }

        Long personalId = (Long) session.getAttribute("usuarioId");

        try {
            Ficha ficha = fichaService.buscarFicha(id, personalId);

            model.addAttribute("ficha", ficha);

            return "adicionar-exercicio";

        } catch (SecurityException e) {
            return "redirect:/minhas-fichas";
        }
    }

    @PostMapping("/adicionar-exercicio/{id}")
    public String adicionarExercicio(
            @PathVariable Long id,
            @RequestParam String nome,
            HttpSession session,
            Model model) {

        if (session.getAttribute("usuarioId") == null ||
                !"PERSONAL".equals(session.getAttribute("tipoConta"))) {
            return "redirect:/login";
        }

        Long personalId = (Long) session.getAttribute("usuarioId");

        try {
            fichaService.adicionarExercicio(id, nome, personalId);

        } catch (SecurityException e) {
            return "redirect:/minhas-fichas";

        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());

            return adicionarExercicio(id, session, model);
        }

        return "redirect:/minhas-fichas";
    }
}
