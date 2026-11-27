
package com.fitTrack.FitTrack.controller;

import com.fitTrack.FitTrack.service.AcompanhamentoService;
import com.fitTrack.FitTrack.service.UsuarioService;
import com.fitTrack.FitTrack.service.TreinoService;
import com.fitTrack.FitTrack.model.Usuario;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class AcompanhamentoController {

    private final AcompanhamentoService service;
    private final UsuarioService usuarioService;
    private final TreinoService treinoService;

    public AcompanhamentoController(
            AcompanhamentoService service,
            UsuarioService usuarioService,
            TreinoService treinoService) {

        this.service = service;
        this.usuarioService = usuarioService;
        this.treinoService = treinoService;
    }

    @GetMapping("/registrar-acompanhamento")
    public String registrarAcompanhamento(
            @RequestParam(required = false) Long alunoId,
            HttpSession session,
            Model model) {

        if (session.getAttribute("usuarioId") == null ||
                !"PERSONAL".equals(session.getAttribute("tipoConta"))) {
            return "redirect:/login";
        }

        Long personalId = (Long) session.getAttribute("usuarioId");

        List<Usuario> alunos = usuarioService.listarAlunos(personalId);

        model.addAttribute("alunos", alunos);

        if (alunoId != null) {

            boolean alunoValido = false;

            for (Usuario aluno : alunos) {
                if (aluno.getId().equals(alunoId)) {
                    alunoValido = true;
                    break;
                }
            }

            if (!alunoValido) {
                return "redirect:/registrar-acompanhamento";
            }

            model.addAttribute("alunoId", alunoId);
            model.addAttribute("treinos",
                    treinoService.listarTreinos(alunoId));
        }

        return "registrar-acompanhamento";
    }

    @PostMapping("/registrar-acompanhamento")
    public String salvarAcompanhamento(
            @RequestParam Long alunoId,
            @RequestParam(required = false) Long treinoId,
            @RequestParam String observacao,
            HttpSession session,
            Model model) {

        if (session.getAttribute("usuarioId") == null ||
                !"PERSONAL".equals(session.getAttribute("tipoConta"))) {
            return "redirect:/login";
        }

        Long personalId = (Long) session.getAttribute("usuarioId");

        try {
            service.registrar(personalId, alunoId, treinoId, observacao);

            model.addAttribute("sucesso",
                    "Acompanhamento registrado com sucesso!");

        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());
        }

        return registrarAcompanhamento(alunoId, session, model);
    }

    @GetMapping("/meus-acompanhamentos")
    public String meusAcompanhamentos(
            HttpSession session, Model model) {

        if (session.getAttribute("usuarioId") == null) {
            return "redirect:/login";
        }

        Long usuarioId = (Long) session.getAttribute("usuarioId");
        String tipoConta = (String) session.getAttribute("tipoConta");

        if ("PERSONAL".equals(tipoConta)) {

            model.addAttribute("acompanhamentos",
                    service.listarPorPersonal(usuarioId));

        } else if ("ALUNO".equals(tipoConta)) {

            model.addAttribute("acompanhamentos",
                    service.listarPorAluno(usuarioId));

        } else {
            return "redirect:/login";
        }

        model.addAttribute("tipoConta", tipoConta);

        return "meus-acompanhamentos";
    }
}

