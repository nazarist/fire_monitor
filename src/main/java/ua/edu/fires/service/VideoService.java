package ua.edu.fires.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.edu.fires.entity.User;
import ua.edu.fires.entity.Video;
import ua.edu.fires.repository.VideoRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class VideoService {

    private final VideoRepository videoRepository;

    public List<Video> getPublicVideos() {
        return videoRepository.findByIsPublicTrueOrderByCreatedAtDesc();
    }

    public List<Video> getAllVideos() {
        return videoRepository.findAllByOrderByCreatedAtDesc();
    }

    public Optional<Video> getVideoById(Long id) {
        return videoRepository.findById(id);
    }

    @Transactional
    public Video createVideo(String title, String description, String videoUrl,
                              String thumbnailUrl, Integer duration, User uploadedBy) {
        Video video = new Video();
        video.setTitle(title);
        video.setDescription(description);
        video.setVideoUrl(videoUrl);
        video.setThumbnailUrl(thumbnailUrl);
        video.setDurationSeconds(duration);
        video.setUploadedBy(uploadedBy);
        video.setCreatedAt(LocalDateTime.now());
        video.setIsPublic(true);

        return videoRepository.save(video);
    }

    @Transactional
    public void deleteVideo(Long id) {
        videoRepository.deleteById(id);
    }

    @Transactional
    public Video toggleVisibility(Long id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Відео не знайдено"));
        video.setIsPublic(!video.getIsPublic());
        return videoRepository.save(video);
    }
}
