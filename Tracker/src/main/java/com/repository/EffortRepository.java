package com.repository;
 



import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.entity.Effort;
import com.entity.EffortStatus;
import com.entity.User;
 

@Repository
public interface EffortRepository extends JpaRepository<Effort, Long> {

    List<Effort> findByUser(User user);

    List<Effort> findByUserOrderByWorkDateDesc(User user);

    List<Effort> findByUserAndWorkDate(User user, LocalDate workDate);
    
    Optional<Effort> findByIdAndUser(Long id, User user);
    
    List<Effort> findByStatusOrderByWorkDateDesc(EffortStatus status);
    
    long countByUser(User user);

    long countByUserAndStatus(User user, EffortStatus status);

    List<Effort> findTop5ByUserOrderByWorkDateDesc(User user);

    List<Effort> findByUserAndWorkDateBetween(User user,
            LocalDate startDate,
            LocalDate endDate);
    
    

}