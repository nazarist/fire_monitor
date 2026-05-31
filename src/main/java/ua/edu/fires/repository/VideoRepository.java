package ua.edu.fires.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ua.edu.fires.entity.Video;

import java.util.List;

@Repository
public interface VideoRepository extends JpaRepository<Video, Long> {

    List<Video> findByIsPublicTrueOrderByCreatedAtDesc();

    List<Video> findAllByOrderByCreatedAtDesc();

    boolean existsByTitle(String title);
}
