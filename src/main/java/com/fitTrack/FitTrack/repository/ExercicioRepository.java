
package com.fitTrack.FitTrack.repository;

import com.fitTrack.FitTrack.model.Exercicio;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ExercicioRepository extends JpaRepository<Exercicio, Long> {

    Optional<Exercicio> findFirstByNomeIgnoreCase(String nome);

}
