package com.botcafe.cafe.repository;

import com.botcafe.cafe.domain.Drink;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DrinkRepository extends JpaRepository<Drink, String> {

    List<Drink> findAllByOrderBySortOrderAsc();
}
