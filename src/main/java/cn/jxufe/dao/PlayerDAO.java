package cn.jxufe.dao;

import cn.jxufe.entity.Player;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlayerDAO extends JpaRepository<Player, Long>, PagingAndSortingRepository<Player, Long> {
    Page<Player> findByNicknameContaining(String nickname, Pageable pageable);
}
