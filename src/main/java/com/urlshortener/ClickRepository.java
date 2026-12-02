package com.urlshortener;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ClickRepository extends JpaRepository<Click,Long>{
 long countByUrlId(Long id);
 List<Click> findTop100ByUrlIdOrderByClickedAtDesc(Long id);
}