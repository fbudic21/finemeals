package edu.unizg.foi.diplomski.fbudic21.finemeals.repository;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.Calories;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CaloriesRepository extends JpaRepository<Calories, Long> {
}
