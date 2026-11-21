
package com.fitTrack.FitTrack.controller;

import com.fitTrack.FitTrack.model.Usuario;
import com.fitTrack.FitTrack.repository.UsuarioRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.ui.Model;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Controller
public class CadastroController {

    private final UsuarioRepository repository;

    public CadastroController(UsuarioRepository repository) {
        this.repository = repository;
    }

    @PostMapping("/cadastro")
    public String cadastrar(
            @RequestParam String nome,
            @RequestParam String email,
            @RequestParam String senha,
            @RequestParam String tipoConta,
            Model model) {

        if (nome.isBlank() || email.isBlank() || senha.isBlank()
                || (!tipoConta.equals("ALUNO") && !tipoConta.equals("PERSONAL"))) {
            model.addAttribute("erro", "Preencha os dados corretamente.");
            return "cadastro";
        }

        if (repository.existsByEmail(email)) {
            model.addAttribute("erro", "E-mail já cadastrado.");
            return "cadastro";
        }

        Usuario usuario = new Usuario();
        usuario.setNome(nome);
        usuario.setEmail(email);
        usuario.setSenha(new BCryptPasswordEncoder().encode(senha));
        usuario.setTipoConta(tipoConta);

        repository.save(usuario);

        return "redirect:/login";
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

        if (nome.isBlank() || email.isBlank() || senha.isBlank()) {
            model.addAttribute("erro", "Preencha todos os campos.");
            return "cadastrar-aluno";
        }

        if (repository.existsByEmail(email)) {
            model.addAttribute("erro", "E-mail já cadastrado.");
            return "cadastrar-aluno";
        }

        Long personalId = (Long) session.getAttribute("usuarioId");
        Usuario personal = repository.findById(personalId).orElse(null);

        if (personal == null || !"PERSONAL".equals(personal.getTipoConta())) {
            return "redirect:/login";
        }

        Usuario aluno = new Usuario();
        aluno.setNome(nome);
        aluno.setEmail(email);
        aluno.setSenha(new BCryptPasswordEncoder().encode(senha));
        aluno.setTipoConta("ALUNO");
        aluno.setPersonal(personal);

        repository.save(aluno);

        model.addAttribute("sucesso", "Aluno cadastrado com sucesso!");
        return "cadastrar-aluno";
    }

}
