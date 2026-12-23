package cn.jxufe.dao;

import cn.jxufe.bean.Seed;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SeedDAO extends JpaRepository<Seed, Long>, PagingAndSortingRepository<Seed, Long> {
    Page<Seed> findBySeedNameContaining(String seedName, Pageable pageable);
}
