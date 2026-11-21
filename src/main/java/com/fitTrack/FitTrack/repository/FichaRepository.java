package com.fitTrack.FitTrack.repository;

import com.fitTrack.FitTrack.model.Ficha;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FichaRepository extends JpaRepository<Ficha, Long> {

    List<Ficha> findByPersonalId(Long personalId);
    List<Ficha> findByAlunoId(Long alunoId);

}