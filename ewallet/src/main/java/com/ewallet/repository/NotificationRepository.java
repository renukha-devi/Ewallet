package com.ewallet.repository;
import com.ewallet.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserIdOrderByDateDescTimeDesc(Long userId);
    long countByUserIdAndIsRead(Long userId, boolean isRead);
}
