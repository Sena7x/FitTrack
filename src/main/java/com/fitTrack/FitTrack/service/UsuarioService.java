package com.fitTrack.FitTrack.service;

import com.fitTrack.FitTrack.model.Usuario;
import com.fitTrack.FitTrack.repository.UsuarioRepository;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;

    public UsuarioService(UsuarioRepository repository) {
        this.repository = repository;
    }

    public void cadastrar(String nome, String email, String senha) {

        if (nome.isBlank() || email.isBlank() || senha.isBlank()) {
            throw new IllegalArgumentException("Preencha todos os campos.");
        }

        if (repository.existsByEmail(email)) {
            throw new IllegalArgumentException("E-mail já cadastrado.");
        }

        Usuario usuario = new Usuario();
        usuario.setNome(nome);
        usuario.setEmail(email);
        usuario.setSenha(new BCryptPasswordEncoder().encode(senha));
        usuario.setTipoConta("PERSONAL");

        repository.save(usuario);
    }

    public void cadastrarAluno(String nome, String email,
            String senha, Long personalId) {

        if (nome.isBlank() || email.isBlank() || senha.isBlank()) {
            throw new IllegalArgumentException("Preencha todos os campos.");
        }

        if (repository.existsByEmail(email)) {
            throw new IllegalArgumentException("E-mail já cadastrado.");
        }

        Usuario personal = repository.findById(personalId).orElse(null);

        if (personal == null || !"PERSONAL".equals(personal.getTipoConta())) {
            throw new SecurityException("Personal inválido.");
        }

        Usuario aluno = new Usuario();
        aluno.setNome(nome);
        aluno.setEmail(email);
        aluno.setSenha(new BCryptPasswordEncoder().encode(senha));
        aluno.setTipoConta("ALUNO");
        aluno.setPersonal(personal);

        repository.save(aluno);
    }

    public Usuario autenticar(String email, String senha) {

        if (email.isBlank() || senha.isBlank()) {
            throw new IllegalArgumentException("Preencha todos os campos.");
        }

        Usuario usuario = repository.findByEmail(email).orElse(null);

        if (usuario == null || !new BCryptPasswordEncoder().matches(senha, usuario.getSenha())) {
            throw new IllegalArgumentException("E-mail ou senha incorretos.");
        }

        return usuario;
    }

    public java.util.List<Usuario> listarAlunos(Long personalId) {
        return repository.findByPersonalIdAndTipoConta(personalId, "ALUNO");
    }

    public Usuario consultarDados(Long usuarioId) {

        return repository.findById(usuarioId)
                .orElseThrow(() -> new SecurityException("Usuário inválido."));
    }

    public void atualizarDados(Long usuarioId, String nome,
            String email, String senhaAtual, String novaSenha) {

        if (nome.isBlank() || email.isBlank()) {
            throw new IllegalArgumentException("Preencha o nome e o e-mail.");
        }

        Usuario usuario = consultarDados(usuarioId);

        Usuario outroUsuario = repository.findByEmail(email).orElse(null);

        if (outroUsuario != null &&
                !outroUsuario.getId().equals(usuarioId)) {

            throw new IllegalArgumentException("E-mail já cadastrado.");
        }

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        if (senhaAtual == null || senhaAtual.isBlank() ||
                !encoder.matches(senhaAtual, usuario.getSenha())) {

            throw new IllegalArgumentException("Senha atual incorreta.");
        }

        if (novaSenha != null && !novaSenha.isBlank()) {
            usuario.setSenha(encoder.encode(novaSenha));
        }

        usuario.setNome(nome);
        usuario.setEmail(email);

        repository.save(usuario);
    }
}
